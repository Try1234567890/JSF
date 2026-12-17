package com.github.jsf.dynamic_placeholders.phases.resolution.parser.types.text;

import com.github.jsf.dynamic_placeholders.phases.resolution.parser.types.ParameterType;
import com.github.jsf.dynamic_placeholders.phases.resolution.scanner.beans.DPDelimiterSet;
import com.github.jsf.text.Text;
import com.github.utilities.beans.optionals.OptionalValue;

public class CharType extends ParameterType<Character> {
    @Override
    protected OptionalValue<Character> _is(Text str, DPDelimiterSet set) {
        if (str.length() == 1) {
            char ch = str.charAt(0);
            return OptionalValue.of(ch);
        }
        return OptionalValue.empty();
    }

    @SuppressWarnings({"unchecked", "WrapperTypeMayBePrimitive"})
    @Override
    public <O_T> OptionalValue<O_T> as(Character value, Class<? extends O_T> type) {
        if (Byte.class.isAssignableFrom(type)) {
            Byte asByte = (byte) value.charValue();
            return OptionalValue.of((O_T) asByte);
        }
        return super.as(value, type);
    }
}
