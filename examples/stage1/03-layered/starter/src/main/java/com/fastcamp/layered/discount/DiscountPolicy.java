package com.fastcamp.layered.discount;

/** 할인 정책 규격. 구현체가 2개 → 같은 타입 빈이 여러 개인 상황을 실습한다. */
public interface DiscountPolicy {
    int discount(int price);
    String name();
}
