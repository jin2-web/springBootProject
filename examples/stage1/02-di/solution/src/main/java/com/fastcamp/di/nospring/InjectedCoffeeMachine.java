package com.fastcamp.di.nospring;

import com.fastcamp.di.coffee.CoffeeBean;

/**
 * [개선] 원두를 생성자로 '밖에서' 넣어 받는다 = 의존성 주입(DI).
 * 아직 스프링은 쓰지 않았다. 조립은 PlainJavaMain 이 직접 한다.
 */
public class InjectedCoffeeMachine {

    private final CoffeeBean bean;

    public InjectedCoffeeMachine(CoffeeBean bean) {
        this.bean = bean;
    }

    public String brew() {
        return bean.name() + " 커피 완성!";
    }
}
