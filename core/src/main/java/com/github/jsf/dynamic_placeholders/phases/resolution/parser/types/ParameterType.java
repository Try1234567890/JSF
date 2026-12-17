package com.github.jsf.dynamic_placeholders.phases.resolution.parser.types;

import com.github.jsf.dynamic_placeholders.phases.resolution.parser.types.text.StringType;
import com.github.jsf.dynamic_placeholders.phases.resolution.scanner.beans.DPDelimiterSet;
import com.github.jsf.text.Text;
import com.github.utilities.beans.optionals.OptionalValue;

public abstract class ParameterType<T> {
    protected boolean hadQuotes;

    protected abstract OptionalValue<T> _is(Text str, DPDelimiterSet set);

    @SuppressWarnings("unchecked")
    public <O_T> OptionalValue<O_T> as(T value, Class<? extends O_T> type) {
        if (String.class.isAssignableFrom(type)) {
            String asString = String.valueOf(value);
            return OptionalValue.ofNotNull((O_T) asString);
        }
        return OptionalValue.empty();
    }

    public OptionalValue<T> is(Text str, DPDelimiterSet set) {
        Text unquoted = str.unquote();
        hadQuotes = str != unquoted;
        return _is(unquoted, set);
    }

    public static Type typize(Text text, DPDelimiterSet set) {
        for (ParameterType<?> type : ParameterTypes.all()) {
            OptionalValue<?> object = type.is(text, set);
            if (object.isPresent()) return new Type(type, object.get());
        }
        return new Type(new StringType(), text.unquote().toString());
    }

    public record Type(ParameterType<?> type, Object object) {
    }

}
