package com.fastcamp.di.coffee;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * [비교용] 필드 주입 — 동작은 하지만 권장하지 않는다.
 * - final 을 붙일 수 없다.
 * - 스프링 없이 new FieldInjectionCoffeeMachine() 하면 bean 이 null → NullPointerException.
 *   그래서 단위 테스트에서 원두를 바꿔 끼우기 어렵다.
 */
@Component
public class FieldInjectionCoffeeMachine {

    @Autowired
    private CoffeeBean bean;

    public String brew() {
        return bean.name() + " 커피 완성!";
    }
}
