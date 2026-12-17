package com.github.jsf.text.cases;

import com.github.utilities.preconditions.Preconditions;

import java.util.ArrayList;
import java.util.List;

public interface TextCase {

    static boolean areEquals(TextCase one, TextCase two) {
        return Preconditions.notNullArgument(one, "one").getClass()
                .equals(Preconditions.notNullArgument(two, "two").getClass());
    }

    static TextCase of(String text) {
        return TextCases.getInstance().detect(text).orElseGet(UnknownCase::get);
    }

    /**
     * Checks if the given {@code text} is written in this case.
     *
     * @param text the text to check
     * @return {@code true} if it is written in this case, otherwise {@code false}
     */
    boolean hasCase(String text);

    /**
     * Converts the given {@code text} to space case.
     *
     * @param text The text to convert.
     * @return A new array containing the parts of the text.
     */
    String[] toSpaceCase(String text);

    /**
     * Build a string with this case pattern from the {@code text} given.
     * <p>
     * The text is first converted to space case and then to this case pattern.
     *
     * @param text The text to convert.
     * @return A new string with this case pattern.
     */
    default String fromSpaceCase(String text) {
        TextCase textCase = of(text);
        return fromSpaceCase(textCase.toSpaceCase(text));
    }

    /**
     * Build a string with this case pattern from the to lower case words
     * of a text presents inside the given {@code spaceCase}
     *
     * @param spaceCase The array of lower case words.
     * @return A new string with this case pattern.
     */
    String fromSpaceCase(String[] spaceCase);

    /**
     * Splits the text in words using the given {@code delimiter}
     *
     * @param text The text to split
     * @param delimiter the delimiter used to split the words
     * @return A new array containing the parts of the text
     */
    default String[] getWords(String text, char delimiter) {
        if (text.isEmpty()) return new String[0];
        List<String> words = new ArrayList<>();
        int tail = -1, head;
        while ((tail = text.indexOf(delimiter, head = tail + 1)) != -1) {
            String word = text.substring(head, tail);
            words.add(word.toLowerCase());
        }

        if (head < text.length()) {
            String word = text.substring(head);
            words.add(word.toLowerCase());
        }

        return words.toArray(String[]::new);
    }
}
