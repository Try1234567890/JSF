package com.github.jsf.dynamic_placeholders.registries;

import com.github.jsf.dynamic_placeholders.components.ComponentsInfo;
import com.github.jsf.dynamic_placeholders.components.impls.actions.*;
import com.github.jsf.dynamic_placeholders.names.UName;
import com.github.utilities.beans.optionals.OptionalValue;
import com.github.utilities.preconditions.Preconditions;

import java.util.Map;
import java.util.function.Function;

public class Actions extends ComponentsRegistry<Action> {
    private Actions() {
        register(Console.ID, Console::new);
        register(Env.ID, Env::new);
        register(GenerateUUID.ID, GenerateUUID::new);
        register(Hash.ID, Hash::new);
        register(HttpGet.ID, HttpGet::new);
        register(NowDate.ID, NowDate::new);
        register(NowTime.ID, NowTime::new);
        register(Property.ID, Property::new);
        register(RandomChoice.ID, RandomChoice::new);
        register(RandomNumber.ID, RandomNumber::new);
        register(ReadFile.ID, ReadFile::new);
        register(ThreadName.ID, ThreadName::new);
        register(WriteFile.ID, WriteFile::new);
    }

    private record Holder() {
        private static final Actions INSTANCE = new Actions();
    }
    public static Actions getInstance() {
        return Holder.INSTANCE;
    }

    public static Actions newAction(UName name, Function<ComponentsInfo, Action> action) {
        Preconditions.notNullArgument(action, "action");
        getInstance().register(name, action);
        return getInstance();
    }

    public static OptionalValue<Function<ComponentsInfo, Action>> getAction(UName name) {
        return getInstance().getValue(Preconditions.notNullArgument(name, "name"));
    }

    public static OptionalValue<Function<ComponentsInfo, Action>> getAction(String name) {
        Preconditions.notNullArgument(name, "name");

        for (Map.Entry<UName, Function<ComponentsInfo, Action>> entry : getInstance()) {
            UName actionName = entry.getKey();

            if (actionName.is(name)) return OptionalValue.of(entry.getValue());
        }

        return OptionalValue.empty();
    }
}