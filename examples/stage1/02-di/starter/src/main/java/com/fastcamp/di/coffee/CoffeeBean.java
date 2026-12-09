package com.fastcamp.di.coffee;

/**
 * 원두 '규격'. 커피머신은 구체적인 원두가 아니라 이 인터페이스에만 의존한다.
 */
public interface CoffeeBean {
    String name();
}
