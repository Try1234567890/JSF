package com.github.jsf.dynamic_placeholders.components.impls.functions;

import com.github.jsf.dynamic_placeholders.components.ComponentsInfo;
import com.github.jsf.dynamic_placeholders.names.UName;

public class Split extends Function {
    public static final UName ID = new UName("split");
    public static final UName SPLITTER = new UName("splitter", "s");

    public Split(ComponentsInfo infos) {
        super(ID, infos);
    }

    @Override
    public String evaluate(String actionResult) {
        String splitter = as(SPLITTER, String.class)
                .orElseThrow(() -> new IllegalArgumentException("The parameter " + SPLITTER + " is required for \"" + ID + "\" function"));

        return String.join("\n", actionResult.split(splitter));
    }
}
