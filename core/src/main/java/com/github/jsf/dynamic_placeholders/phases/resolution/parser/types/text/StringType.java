package com.github.jsf.dynamic_placeholders.phases.resolution.parser.types.text;

import com.github.jsf.dynamic_placeholders.phases.resolution.parser.types.ParameterType;
import com.github.jsf.dynamic_placeholders.phases.resolution.scanner.beans.DPDelimiterSet;
import com.github.jsf.text.Text;
import com.github.utilities.beans.optionals.OptionalValue;

public class StringType extends ParameterType<String> {
    @Override
    protected OptionalValue<String> _is(Text str, DPDelimiterSet set) {
        return OptionalValue.of(str.toString());
    }

    @SuppressWarnings({"unchecked", "WrapperTypeMayBePrimitive"})
    @Override
    public <O_T> OptionalValue<O_T> as(String value, Class<? extends O_T> type) {
        if (Character.class.isAssignableFrom(type) && value.length() == 1) {
            Character ch = value.charAt(0);
            return OptionalValue.of((O_T) ch);
        }
        if (Character[].class.isAssignableFrom(type)) {
            char[]  chars = value.toCharArray();
            return OptionalValue.of((O_T) chars);
        }
        if (Byte[].class.isAssignableFrom(type)) {
            byte[]  bytes = value.getBytes();
            return OptionalValue.of((O_T) bytes);
        }
        return super.as(value, type);
    }
}
