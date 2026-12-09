package com.fastcamp.di.coffee;

import org.springframework.stereotype.Component;

@Component // 스프링 컨테이너에 '빈'으로 등록 → CoffeeMachine 에 주입된다
public class RobustaBean implements CoffeeBean {
    @Override
    public String name() {
        return "로부스타";
    }
}
