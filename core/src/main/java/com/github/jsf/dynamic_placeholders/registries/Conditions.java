package com.github.jsf.dynamic_placeholders.registries;

import com.github.jsf.dynamic_placeholders.components.ComponentsInfo;
import com.github.jsf.dynamic_placeholders.components.impls.conditions.*;
import com.github.jsf.dynamic_placeholders.names.UName;
import com.github.utilities.preconditions.Preconditions;

import java.util.Map;
import com.github.utilities.beans.optionals.OptionalValue;
import java.util.function.Function;

public class Conditions extends ComponentsRegistry<Condition> {
    private Conditions() {
        register(IfContains.ID, IfContains::new);
        register(IfDate.ID, IfDate::new);
        register(IfEnv.ID, IfEnv::new);
        register(IfFileExists.ID, IfFileExists::new);
        register(IfNumber.ID, IfNumber::new);
        register(IfProperty.ID, IfProperty::new);
        register(IfTime.ID, IfTime::new);
    }

    private record Holder() {
        private static final Conditions INSTANCE = new Conditions();
    }

    public static Conditions getInstance() {
        return Holder.INSTANCE;
    }

    public static Conditions newCondition(UName name, Function<ComponentsInfo, Condition> condition) {
        Preconditions.notNullArgument(condition, "condition");
        getInstance().register(name, condition);
        return getInstance();
    }

    public static OptionalValue<Function<ComponentsInfo, Condition>> getCondition(UName name) {
        return getInstance().getValue(Preconditions.notNullArgument(name, "name"));
    }

    public static OptionalValue<Function<ComponentsInfo, Condition>> getCondition(String name) {
        Preconditions.notNullArgument(name, "name");

        for (Map.Entry<UName, Function<ComponentsInfo, Condition>> entry : getInstance()) {
            UName actionName = entry.getKey();

            if (actionName.is(name)) return OptionalValue.of(entry.getValue());
        }

        return OptionalValue.empty();
    }
}