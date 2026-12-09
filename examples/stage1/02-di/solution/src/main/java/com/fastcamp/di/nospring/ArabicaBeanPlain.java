package com.fastcamp.di.nospring;

import com.fastcamp.di.coffee.CoffeeBean;

public class ArabicaBeanPlain implements CoffeeBean {
    @Override
    public String name() {
        return "아라비카";
    }
}
