package com.github.jsf.text.cases;

import com.github.utilities.beans.optionals.OptionalValue;
import com.github.utilities.registries.RegistrySet;

import java.util.function.Predicate;

public class TextCases extends RegistrySet<TextCase> {

    private TextCases() {
        register(new AlternateCase());
        register(new CamelCase());
        register(new DotCase());
        register(new PascalCase());
        register(new SnakeCase());
        register(new TrainCase());
    }

    private record Holder() {
        private static final TextCases INSTANCE = new TextCases();
    }

    public static TextCases getInstance() {
        return Holder.INSTANCE;
    }

    public OptionalValue<TextCase> detect(String text) {
        for (TextCase c : this) {
            if (c.hasCase(text)) return OptionalValue.of(c);
        }
        return OptionalValue.empty();
    }

    @Override
    public OptionalValue<TextCase> getElement(TextCase element) {
        return super.getElement(element);
    }

    @Override
    public OptionalValue<TextCase> getElement(Predicate<TextCase> predicate) {
        return super.getElement(predicate);
    }
}
