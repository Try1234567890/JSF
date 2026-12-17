package com.github.jsf;

import com.github.jsf.dynamic_placeholders.phases.Formatter;
import com.github.jsf.text.Text;

public class Main {

    static void main(String[] args) {
        test1();
        test2();
    }

    private static void test1() {
        String result = new Formatter(Text.of("{#[env(v=PATH)]/[split(s=;)]}"))
                .asDynamicPlaceholder()
                .lookup()
                .evaluate();

        IO.println(result);
    }

    private static void test2() {
        String result = new Formatter(Text.of("#[now_date()]"))
                .asAction()
                .lookup()
                .evaluate();

        IO.println(result);
    }
}
