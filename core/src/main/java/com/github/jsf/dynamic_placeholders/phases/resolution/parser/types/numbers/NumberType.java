package com.github.jsf.dynamic_placeholders.phases.resolution.parser.types.numbers;

import com.github.jsf.dynamic_placeholders.phases.resolution.parser.types.ParameterType;
import com.github.jsf.dynamic_placeholders.phases.resolution.scanner.beans.DPDelimiterSet;
import com.github.jsf.text.Text;

import javax.swing.*;
import com.github.utilities.beans.optionals.OptionalValue;

public abstract class NumberType<N extends Number> extends ParameterType<N> {

    protected abstract N parse(Text str) throws NumberFormatException;

    @Override
    protected OptionalValue<N> _is(Text str, DPDelimiterSet set) {
        if (str.matches("\\d+")) {
            try {
                N number = parse(str);
                return OptionalValue.of(number);
            } catch (NumberFormatException _) {
            }
        }
        return OptionalValue.empty();
    }
}
