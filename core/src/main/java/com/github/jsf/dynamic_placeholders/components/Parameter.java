package com.github.jsf.dynamic_placeholders.components;

import com.github.jsf.dynamic_placeholders.phases.resolution.parser.types.ParameterType;

import com.github.utilities.beans.optionals.OptionalValue;

public record Parameter<T>(String name, ParameterType<T> type, T value) {

    public <O_T> OptionalValue<O_T> value(Class<O_T> type) {
        if (type.isInstance(value)) {
            return OptionalValue.of(type.cast(value));
        } else {
            return type().as(value, type).or(OptionalValue::empty);
        }
    }

}
