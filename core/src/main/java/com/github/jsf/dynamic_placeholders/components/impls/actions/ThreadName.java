package com.github.jsf.dynamic_placeholders.components.impls.actions;

import com.github.jsf.dynamic_placeholders.components.ComponentsInfo;
import com.github.jsf.dynamic_placeholders.names.UName;

public class ThreadName extends Action {
    public static final UName ID = new UName("thread");

    public ThreadName(ComponentsInfo infos) {
        super(ID, infos);
    }

    @Override
    public String evaluate() {
        return Thread.currentThread().getName();
    }
}
