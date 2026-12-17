package com.github.jsf.dynamic_placeholders.components.impls.conditions;

import com.github.jsf.dynamic_placeholders.components.Parameter;
import com.github.jsf.dynamic_placeholders.names.UName;

import java.util.List;
import com.github.utilities.beans.optionals.OptionalValue;

public interface Comparable {

    UName COMPARATOR = new UName("comparator", "comp");

    List<Parameter<?>> parameters();

    default OptionalValue<Comparator> comparator() {
        try {
            return parameters()
                    .stream()
                    .filter(parameter -> COMPARATOR.is(parameter.name()))
                    .map(parameter -> parameter.value(String.class).orElse(""))
                    .map(Comparator::matches)
                    .findFirst()
                    .orElse(OptionalValue.empty());
        } catch (Exception _) {
            return OptionalValue.empty();
        }
    }
}
