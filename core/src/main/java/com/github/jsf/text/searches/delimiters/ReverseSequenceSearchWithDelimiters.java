package com.github.jsf.text.searches.delimiters;

import com.github.jsf.scanners.delimiters.Delimiter;
import com.github.jsf.text.Text;
import com.github.utilities.preconditions.Preconditions;

public final class ReverseSequenceSearchWithDelimiters extends ReverseSearchWithDelimiters {
    private final char[] sequence;

    private ReverseSequenceSearchWithDelimiters(char[] text, char[] sequence, int offset, int length, Delimiter[] delimiters) {
        super(text, offset, length, delimiters);
        this.sequence = Preconditions.notNullArgument(sequence, "sequence");
    }

    public static ReverseSequenceSearchWithDelimiters of(char[] text, String sequence, int offset, int length, Delimiter... delimiters) {
        return new ReverseSequenceSearchWithDelimiters(
                text,
                Preconditions.notNullArgument(sequence, "sequence").toCharArray(),
                offset,
                length,
                delimiters
        );
    }

    public static ReverseSequenceSearchWithDelimiters of(Text text, String sequence, int offset, int length, Delimiter... delimiters) {
        return new ReverseSequenceSearchWithDelimiters(
                Preconditions.notNullArgument(text, "text").toCharArray(),
                Preconditions.notNullArgument(sequence, "sequence").toCharArray(),
                offset,
                length,
                delimiters
        );
    }

    public static ReverseSequenceSearchWithDelimiters of(String text, String sequence, int offset, int length, Delimiter... delimiters) {
        return new ReverseSequenceSearchWithDelimiters(
                Preconditions.notNullArgument(text, "text").toCharArray(),
                Preconditions.notNullArgument(sequence, "sequence").toCharArray(),
                offset,
                length,
                delimiters
        );
    }

    public char[] sequence() {
        return sequence;
    }

    @Override
    protected boolean matches(int offset) {
        return matches(sequence, offset);
    }
}





















