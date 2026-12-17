package com.github.jsf.scanners.delimiters;

import com.github.jsf.dynamic_placeholders.names.UName;
import com.github.utilities.beans.optionals.OptionalValue;
import com.github.utilities.registries.Registry;

import java.util.*;

public class DelimiterSet extends Registry<UName, Delimiter> {

    public DelimiterSet(Map<UName, Delimiter> delimiters) {
        super(delimiters);
    }

    public DelimiterSet() {
        this(new HashMap<>());
    }

    public DelimiterSet newDelimiter(UName name, Delimiter delimiter) {
        register(name, delimiter);
        return this;
    }

    public OptionalValue<Delimiter> getDelimiter(UName name) {
        return OptionalValue.of(entries()
                .filter((entry) -> entry.getKey().equals(name))
                .findFirst()
                .map(Map.Entry::getValue)
                .orElse(null));
    }

    public boolean contains(UName name) {
        return getInternal().containsKey(name);
    }

    public OptionalValue<Delimiter> getDelimiter(String name) {
        return OptionalValue.of(entries()
                .filter((entry) -> entry.getKey().is(name))
                .findFirst()
                .map(Map.Entry::getValue)
                .orElse(null));
    }

    public boolean contains(String name) {
        return entries().anyMatch((entry) -> entry.getKey().is(name));
    }

    public Set<UName> getNames() {
        return get().keySet();
    }

    public Collection<Delimiter> getDelimiters() {
        return get().values();
    }
}
