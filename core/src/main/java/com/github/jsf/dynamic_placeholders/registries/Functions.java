package com.github.jsf.dynamic_placeholders.registries;

import com.github.jsf.dynamic_placeholders.components.ComponentsInfo;
import com.github.jsf.dynamic_placeholders.components.impls.functions.*;
import com.github.jsf.dynamic_placeholders.names.UName;
import com.github.utilities.beans.optionals.OptionalValue;
import com.github.utilities.preconditions.Preconditions;

import java.util.Map;

public class Functions extends ComponentsRegistry<Function> {
    private Functions() {
        register(Base64Encode.ID, Base64Encode::new);
        register(DefaultIfEmpty.ID, DefaultIfEmpty::new);
        register(LowerCase.ID, LowerCase::new);
        register(PrefixSuffix.ID, PrefixSuffix::new);
        register(RegexExtract.ID, RegexExtract::new);
        register(Replace.ID, Replace::new);
        register(Split.ID, Split::new);
        register(Trim.ID, Trim::new);
        register(Truncate.ID, Truncate::new);
        register(UpperCase.ID, UpperCase::new);
        register(UrlEncode.ID, UrlEncode::new);
    }

    private record Holder() {
        private static final Functions INSTANCE = new Functions();
    }

    public static Functions getInstance() {
        return Holder.INSTANCE;
    }

    public static Functions newCondition(UName name, java.util.function.Function<ComponentsInfo, Function> function) {
        Preconditions.notNullArgument(function, "function");
        getInstance().register(name, function);
        return getInstance();
    }

    public static OptionalValue<java.util.function.Function<ComponentsInfo, Function>> getFunction(UName name) {
        return getInstance().getValue(Preconditions.notNullArgument(name, "name"));
    }

    public static OptionalValue<java.util.function.Function<ComponentsInfo, Function>> getFunction(String name) {
        Preconditions.notNullArgument(name, "name");

        for (Map.Entry<UName, java.util.function.Function<ComponentsInfo, Function>> entry : getInstance()) {
            UName actionName = entry.getKey();

            if (actionName.is(name)) return OptionalValue.of(entry.getValue());
        }

        return OptionalValue.empty();
    }
}