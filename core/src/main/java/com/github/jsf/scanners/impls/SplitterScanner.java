package com.github.jsf.scanners.impls;

import com.github.jsf.scanners.ScannerOptions;
import com.github.jsf.scanners.delimiters.Delimiter;
import com.github.jsf.scanners.IllegalComponentException;
import com.github.jsf.scanners.Scanner;
import com.github.jsf.scanners.beans.IndexedComponent;
import com.github.jsf.scanners.delimiters.StringDelimiter;
import com.github.jsf.text.Text;
import com.github.utilities.preconditions.Preconditions;

import java.util.List;
import com.github.utilities.beans.optionals.OptionalValue;

public class SplitterScanner extends Scanner<IndexedComponent> {
    private final StringDelimiter splitter;

    public SplitterScanner(Text text, ScannerOptions options, StringDelimiter splitter) throws NullPointerException, IllegalArgumentException {
        super(text, options);
        this.splitter = Preconditions.notNullArgument(splitter, "splitter");
    }

    public SplitterScanner(Text text, StringDelimiter splitter) throws NullPointerException, IllegalArgumentException {
        super(text);
        this.splitter = Preconditions.notNullArgument(splitter, "splitter");
    }


    public StringDelimiter getSplitter() {
        return splitter;
    }

    @Override
    public OptionalValue<IndexedComponent> scanFirst(int offset, int length) throws IllegalComponentException {
        String splitStr = getSplitter().value();
        int splitterIndex = text().indexOfNonBetween(splitStr, offset, length, options().EXCLUDERS.toArray(new Delimiter[0]));
        if (splitterIndex == -1) return OptionalValue.empty();

        Text component = text().subtext(offset, splitterIndex);
        return OptionalValue.of(new IndexedComponent(component, offset, splitterIndex));
    }

    @Override
    public OptionalValue<IndexedComponent> scanLast(int offset, int length) throws IllegalComponentException {
        String splitStr = getSplitter().value();
        int splitterIndex = text().lastIndexOfNonBetween(splitStr, offset, length, options().EXCLUDERS.toArray(new Delimiter[0]));
        if (splitterIndex == -1) return OptionalValue.empty();
        int componentStart = splitterIndex - splitStr.length();

        Text component = text().subtext(componentStart, length);
        return OptionalValue.of(new IndexedComponent(component, componentStart, length));
    }

    @Override
    public List<IndexedComponent> scanAll(int offset, int length) throws IllegalComponentException {
        List<IndexedComponent> components = super.scanAll(offset, length);
        if (components.isEmpty()) return components;

        int head = components.getLast().end();
        if (head <= length) {
            Text component = text().subtext(head, length);
            components.add(new IndexedComponent(component, head, length));
        }

        return components;
    }

    @Override
    public boolean hasNext(int offset, int length) {
        return text().indexOfNonBetweenStrings(getSplitter().value(), offset, length) != -1;
    }
}