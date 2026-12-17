package com.github.jsf.dynamic_placeholders.phases.resolution.parser.types;

import com.github.jsf.dynamic_placeholders.phases.resolution.scanner.beans.DPDelimiterSet;
import com.github.jsf.text.Text;

import com.github.utilities.beans.optionals.OptionalValue;

public class BooleanType extends ParameterType<Boolean> {
    @Override
    protected OptionalValue<Boolean> _is(Text str, DPDelimiterSet set) {
        if (str.equalsIgnoreCase("true")
                || str.equalsIgnoreCase("false")) {
            boolean bool = str.asBooleanUnchecked();
            return OptionalValue.of(bool);
        }
        if (str.contentEquals("1")
                || str.contentEquals("0")) {
            boolean bool = str.contentEquals("1");
            return OptionalValue.of(bool);
        }
        return OptionalValue.empty();
    }

    @SuppressWarnings("unchecked")
    @Override
    public <O_T> OptionalValue<O_T> as(Boolean value, Class<? extends O_T> type) {
        if (Number.class.isAssignableFrom(type)) {
            Number number = (value ? 1 : 0);
            return OptionalValue.of((O_T) number);
        }
        return super.as(value, type);
    }
}
