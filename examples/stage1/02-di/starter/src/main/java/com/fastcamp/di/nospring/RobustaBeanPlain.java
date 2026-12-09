package com.fastcamp.di.nospring;

import com.fastcamp.di.coffee.CoffeeBean;

public class RobustaBeanPlain implements CoffeeBean {
    @Override
    public String name() {
        return "로부스타";
    }
}
