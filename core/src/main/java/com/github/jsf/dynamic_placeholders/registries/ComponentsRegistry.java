package com.github.jsf.dynamic_placeholders.registries;

import com.github.jsf.dynamic_placeholders.components.Component;
import com.github.jsf.dynamic_placeholders.names.UName;
import com.github.jsf.dynamic_placeholders.components.ComponentsInfo;
import com.github.utilities.registries.Registry;
import com.github.utilities.preconditions.Preconditions;

import java.util.Map;
import com.github.utilities.beans.optionals.OptionalValue;
import java.util.function.Function;

public abstract class ComponentsRegistry<C extends Component<?>> extends Registry<UName, Function<ComponentsInfo, C>> {

    public OptionalValue<Function<ComponentsInfo, C>> getComponent(UName name) {
        return getValue(Preconditions.notNullArgument(name, "name"));
    }

    public OptionalValue<Function<ComponentsInfo, C>> getComponent(String name) {
        Preconditions.notNullArgument(name, "name");

        for (Map.Entry<UName, Function<ComponentsInfo, C>> entry : this) {
            UName actionName = entry.getKey();

            if (actionName.is(name)) return OptionalValue.of(entry.getValue());
        }

        return OptionalValue.empty();
    }
}
