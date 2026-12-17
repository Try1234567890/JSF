package com.github.jsf.dynamic_placeholders;

import com.github.jsf.dynamic_placeholders.components.impls.actions.Property;
import com.github.jsf.dynamic_placeholders.components.impls.conditions.IfDate;
import com.github.jsf.dynamic_placeholders.components.impls.functions.Truncate;
import com.github.jsf.dynamic_placeholders.phases.Formatter;
import com.github.jsf.scanners.IllegalComponentException;
import com.github.jsf.text.Text;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FormatterTest {
    @Test
    void leavesLiteralTextAndQuotedPlaceholdersUntouched() {
        String input = "plain '{#[property(v=x)]}' text";
        var formatter = new Formatter(Text.of(input));
        assertFalse(formatter.containsDynamicPlaceholders());
        assertEquals(input, formatter.format().toString());
        assertTrue(formatter.components().isEmpty());
        assertTrue(formatter.results().isEmpty());
    }

    @Test
    void replacesMultiplePlaceholdersWithoutShiftingLaterOffsets() {
        String first = "{#[property(var=\"jsf.test.missing.one\",def=\"alpha\")]}";
        String second = "{#[property(variable=\"jsf.test.missing.two\",default=\"bravo\")]/[truncate(s=1,e=4)]}";
        var formatter = new Formatter(Text.of("A " + first + " / " + second + "!"));

        assertTrue(formatter.containsDynamicPlaceholders());
        assertFalse(formatter.matchesDynamicPlaceholder());
        assertTrue(formatter.asDynamicPlaceholder().isEmpty());
        assertEquals("A alpha / rav!", formatter.format().toString());
        assertEquals(List.of("alpha", "rav"), formatter.results());
        assertEquals(2, formatter.tokens().size());
        assertEquals(2, formatter.placeholders().size());
        assertEquals(5 + first.length(), formatter.placeholders().getLast().start());
    }

    @Test
    void parsesStandaloneComponentsAndParameterAliases() {
        var action = new Formatter(Text.of("#[property(v=\"java.version\")]")).asAction().orElseThrow(RuntimeException::new);
        assertInstanceOf(Property.class, action);
        assertEquals(System.getProperty("java.version"), action.evaluate());

        var condition = new Formatter(Text.of("@[if_date(d=\"01/01/2000\",comp=\"minor\")]"));
        assertInstanceOf(IfDate.class, condition.asCondition().orElseThrow(RuntimeException::new));

        var function = new Formatter(Text.of("/[truncate(start=2,end=99)]")).asFunction().orElseThrow(RuntimeException::new);
        assertInstanceOf(Truncate.class, function);
        assertEquals("cdef", function.evaluate("abcdef"));
    }

    @Test
    void falseConditionSkipsAnActionThatWouldFailWithoutParameters() {
        var formatter = new Formatter(Text.of("{#[property()]@[if_date(d=\"01/01/2000\",comp=\"greater\")]}"));
        var placeholder = formatter.asDynamicPlaceholder().orElseThrow(RuntimeException::new);
        assertThrows(IllegalArgumentException.class, placeholder::getResult);
        assertEquals("", placeholder.evaluate());
    }

    @Test
    void cachesTheFormattedFileContent(@TempDir Path directory) throws IOException {
        Path file = directory.resolve("example.txt");
        Files.writeString(file, "first");
        var formatter = new Formatter(Text.of("{#[read_file(path=\"" + file + "\")]}"));

        assertEquals("first", formatter.format().toString());
        Files.writeString(file, "second");
        assertEquals("first", formatter.format().toString());
        assertEquals("first", formatter.placeholders().getFirst().getResult());
    }

    @ParameterizedTest
    @ValueSource(strings = {"{#[unknown()]}", "{#[property()]@[unknown()]}", "{#[property()]/[unknown()]}"})
    void rejectsUnregisteredComponentsBeforeEvaluation(String input) {
        var formatter = new Formatter(Text.of(input));
        assertThrows(IllegalComponentException.class, formatter::asDynamicPlaceholder);
    }

    @Test
    void rejectsAnActionWithoutItsRequiredParameter() {
        var action = new Formatter(Text.of("#[property()]")).asAction().orElseThrow(RuntimeException::new);
        assertThrows(IllegalArgumentException.class, action::evaluate);
    }
}
