package com.fastcamp.layered.discount;

import org.springframework.stereotype.Component;

@Component
public class FixDiscountPolicy implements DiscountPolicy {
    @Override
    public int discount(int price) {
        return 1000; // 무조건 1,000원 할인
    }

    @Override
    public String name() {
        return "정액 할인";
    }
}
