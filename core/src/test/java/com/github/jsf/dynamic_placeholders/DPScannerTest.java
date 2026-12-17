package com.github.jsf.dynamic_placeholders;

import com.github.jsf.dynamic_placeholders.phases.resolution.lexer.DPLexer;
import com.github.jsf.dynamic_placeholders.phases.resolution.lexer.tokens.Token;
import com.github.jsf.dynamic_placeholders.phases.resolution.scanner.DPScanner;
import com.github.jsf.dynamic_placeholders.phases.resolution.scanner.beans.DPDelimiterSet;
import com.github.jsf.scanners.IllegalComponentException;
import com.github.jsf.scanners.beans.Range;
import com.github.jsf.scanners.delimiters.Delimiter;
import com.github.jsf.text.Text;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static com.github.jsf.dynamic_placeholders.phases.resolution.lexer.tokens.TokenType.*;
import static com.github.jsf.dynamic_placeholders.phases.resolution.scanner.beans.DPDelimiterSet.DEFAULT;
import static org.junit.jupiter.api.Assertions.*;

class DPScannerTest {
    @Test
    void groupsActionConditionsAndFunctionsInsideOnePlaceholder() {
        String placeholder = "{#[property(v=\"key\")]@[first()]@[second()]/[truncate(s=2)]}";
        var scanner = new DPScanner(Text.of("a " + placeholder + " b"), DEFAULT);
        var component = scanner.scanFirst().orElseThrow(RuntimeException::new);

        assertEquals(new Range(2, 2 + placeholder.length()), component.range());
        assertEquals("#[property(v=\"key\")]", component.action().getComponent().toString());
        assertEquals(List.of("@[first()]", "@[second()]"),
                component.conditions().stream().map(c -> c.getComponent().toString()).toList());
        assertEquals(1, component.functions().size());
        assertEquals("/[truncate(s=2)]", component.functions().getFirst().getComponent().toString());
    }

    @Test
    void supportsCustomDelimitersWithoutChangingDefaults() {
        var set = new DPDelimiterSet()
                .forPlaceholders(Delimiter.of("<<", ">>"))
                .forActions(Delimiter.of("!", ";"))
                .forConditions(Delimiter.of("?", ";"))
                .forFunctions(Delimiter.of("|", ";"));
        var text = Text.of("<<!run;?check;|trim;>>");
        var component = new DPScanner(text, set).scanFirst().orElseThrow(RuntimeException::new);

        assertEquals("!run;", component.action().getComponent().toString());
        assertEquals("?check;", component.conditions().getFirst().getComponent().toString());
        assertEquals("|trim;", component.functions().getFirst().getComponent().toString());
        assertFalse(new DPScanner(text, DEFAULT).hasNext());
    }

    @ParameterizedTest
    @ValueSource(strings = {"{}", "{/[truncate()]}", "{#[one()]#[two()]}"})
    void requiresExactlyOneAction(String input) {
        var scanner = new DPScanner(Text.of(input), DEFAULT);
        assertThrows(IllegalComponentException.class, scanner::scanFirst);
    }

    @Test
    void lexerKeepsQuotedSeparatorsInsideOneValue() {
        var text = Text.of("{#[property(v=\"a,b)=c\",def=\"fallback\")]}");
        var component = new DPScanner(text, DEFAULT).scanFirst().orElseThrow(RuntimeException::new);
        var tokens = new DPLexer(component, DEFAULT).tokenize();

        assertEquals(component.range(), tokens.range());
        assertEquals(List.of(OPEN_ACTION, IDENTIFIER, OPEN_PARAMS,
                        IDENTIFIER, ASSIGN_PARAM, PARAM_VALUE, SPLIT_PARAMS,
                        IDENTIFIER, ASSIGN_PARAM, PARAM_VALUE, CLOSE_PARAMS, CLOSE_ACTION),
                tokens.tokens().stream().map(Token::type).toList());
        assertEquals("\"a,b)=c\"", tokens.at(5).value().orElseThrow(RuntimeException::new));
    }
}
