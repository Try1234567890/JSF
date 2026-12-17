package com.github.jsf.scanners;

import com.github.jsf.scanners.beans.IndexedComponent;
import com.github.jsf.scanners.beans.Range;
import com.github.jsf.scanners.delimiters.CharacterNotAllowedException;
import com.github.jsf.scanners.delimiters.Delimiter;
import com.github.jsf.scanners.impls.BalancedDelimiterScanner;
import com.github.jsf.scanners.impls.DelimiterScanner;
import com.github.jsf.scanners.impls.PrefixScanner;
import com.github.jsf.scanners.impls.SplitterScanner;
import com.github.jsf.text.Text;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class ScannerTest {
    private static final Delimiter BRACES = Delimiter.of("{", "}");

    private static void assertComponent(IndexedComponent component, int start, String expected) {
        assertEquals(expected, component.getComponent().toString());
        assertEquals(new Range(start, start + expected.length()), component.range());
    }

    @Test
    void scansAdjacentComponentsWithMultiCharacterDelimiters() {
        var scanner = new DelimiterScanner(Text.of("x<<a>><<bb>>"), Delimiter.of("<<", ">>"));
        var components = scanner.scanAll();

        assertEquals(2, components.size());
        assertEquals(2, scanner.getComponentCount());
        assertComponent(components.getFirst(), 1, "<<a>>");
        assertComponent(components.getLast(), 6, "<<bb>>");
    }

    @Test
    void boundedSearchKeepsAbsoluteIndices() {
        var scanner = new DelimiterScanner(Text.of("{a} xx {b} {c}"), BRACES);
        assertFalse(scanner.hasNext(3, 7));
        assertTrue(scanner.hasNextFrom(7));
        var components = scanner.scanAll(3, 10);
        assertEquals(1, components.size());
        assertComponent(components.getFirst(), 7, "{b}");
    }

    @ParameterizedTest
    @ValueSource(strings = {"plain text", "'{hidden}'", "\"{hidden}\""})
    void ignoresTextWithoutVisibleDelimiters(String input) {
        var scanner = new DelimiterScanner(Text.of(input), BRACES);
        assertFalse(scanner.hasNext());
        assertTrue(scanner.scanFirst().isEmpty());
        assertTrue(scanner.scanAll().isEmpty());
    }

    @Test
    void customExclusionsApplyOnlyToTheConfiguredScanner() {
        var text = Text.of("[{a}] {b}");
        var options = new ScannerOptions().newExcluder(Delimiter.of("[", "]"));
        assertComponent(new DelimiterScanner(text, options, BRACES).scanFirst().orElseThrow(RuntimeException::new), 6, "{b}");
        assertComponent(new DelimiterScanner(text, BRACES).scanFirst().orElseThrow(RuntimeException::new), 1, "{a}");
    }

    @Test
    void balancedScanReturnsOutermostComponents() {
        var scanner = new BalancedDelimiterScanner(Text.of("{a{b}} {c{d}}"), BRACES);
        assertComponent(scanner.scanFirst().orElseThrow(RuntimeException::new), 0, "{a{b}}");
        assertComponent(scanner.scanAll().getLast(), 7, "{c{d}}");
        assertEquals(2, scanner.scanAll().size());
    }

    @ParameterizedTest
    @ValueSource(strings = {"{a{b}", "a}b", "{open"})
    void rejectsUnbalancedDelimiters(String input) {
        var scanner = new BalancedDelimiterScanner(Text.of(input), BRACES);
        assertThrows(IllegalComponentException.class, scanner::scanFirst);
    }

    @Test
    void prefixScanSkipsQuotedPrefixesAndKeepsQuotedSpaces() {
        var scanner = new PrefixScanner(Text.of("'@skip' @one @\"two words\" end"), "@");
        assertComponent(scanner.scanFirst().orElseThrow(RuntimeException::new), 8, "@one");
        assertComponent(scanner.scanLast().orElseThrow(RuntimeException::new), 13, "@\"two words\"");
    }

    @Test
    void splitsOnlyAtUnquotedSeparators() {
        var scanner = new SplitterScanner(Text.of("\"a,b\",c"), Delimiter.of(","));
        assertTrue(scanner.hasNext());
        assertComponent(scanner.scanFirst().orElseThrow(RuntimeException::new), 0, "\"a,b\"");
        assertFalse(scanner.hasNextTo(5));
        assertTrue(scanner.scanFirstFrom(6).isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {"a b", "a'b", "~", "a\"b"})
    void rejectsIllegalCharactersInEitherDelimiter(String invalid) {
        assertThrows(CharacterNotAllowedException.class, () -> Delimiter.of(invalid, "}"));
        assertThrows(CharacterNotAllowedException.class, () -> Delimiter.of("{", invalid));
    }
}
