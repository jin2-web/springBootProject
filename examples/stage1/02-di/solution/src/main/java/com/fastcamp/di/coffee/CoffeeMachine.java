package com.fastcamp.di.coffee;

import org.springframework.stereotype.Component;

/**
 * 생성자 주입(권장).
 * - final 로 선언해 한 번 주입되면 바뀌지 않는다.
 * - 의존성이 빠지면 컴파일 단계에서 바로 알 수 있다.
 * - 테스트에서 new CoffeeMachine(가짜원두) 로 쉽게 바꿔 끼울 수 있다.
 */
@Component
public class CoffeeMachine {

    private final CoffeeBean bean;

    // 생성자가 하나뿐이면 @Autowired 를 생략해도 스프링이 이 생성자로 주입한다.
    public CoffeeMachine(CoffeeBean bean) {
        this.bean = bean;
    }

    public String brew() {
        return bean.name() + " 커피 완성!";
    }
}
