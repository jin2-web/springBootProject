package com.fastcamp.di.nospring;

/**
 * [문제 상황] 커피머신이 원두를 직접 new 로 만든다.
 * 원두를 바꾸려면 이 클래스의 코드를 고쳐야 한다.
 */
public class HardCodedCoffeeMachine {

    private final ArabicaBeanPlain bean = new ArabicaBeanPlain(); // 원두가 고정됨!

    public String brew() {
        return bean.name() + " 커피 완성!";
    }
}
