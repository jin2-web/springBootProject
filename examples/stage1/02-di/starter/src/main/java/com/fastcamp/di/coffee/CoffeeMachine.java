package com.fastcamp.di.coffee;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class CoffeeMachine {

    // TODO 1: 필드 주입을 '생성자 주입'으로 바꾸세요.
    //   1) @Autowired 를 지우고 필드를 private final 로 변경
    //   2) CoffeeBean 을 매개변수로 받는 생성자 추가
    //   3) 생성자 주입이 필드 주입보다 좋은 점 2가지를 README 또는 노트에 적어 보세요.
    @Autowired
    private CoffeeBean bean;

    public String brew() {
        return bean.name() + " 커피 완성!";
    }
}
