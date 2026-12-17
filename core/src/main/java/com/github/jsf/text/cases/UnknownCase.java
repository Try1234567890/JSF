package com.github.jsf.text.cases;

import java.util.Arrays;

public class UnknownCase implements TextCase {
    private UnknownCase() {
    }

    private static class Holder {
        private static final UnknownCase INSTANCE = new UnknownCase();
    }

    public static UnknownCase get() {
        return Holder.INSTANCE;
    }

    @Override
    public boolean hasCase(String text) {
        return false;
    }

    @Override
    public String[] toSpaceCase(String text) {
        // Split text by ALL space characters.
        return Arrays.stream(text.split("\\s+")).map(String::toLowerCase).toArray(String[]::new);
    }

    @Override
    public String fromSpaceCase(String[] spaceCase) {
        return String.join(" ", spaceCase);
    }
}
