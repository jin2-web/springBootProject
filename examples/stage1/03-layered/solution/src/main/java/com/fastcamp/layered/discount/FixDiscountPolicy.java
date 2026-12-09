package com.fastcamp.layered.discount;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

@Component
@Primary // 같은 타입이 여러 개일 때 '기본으로' 선택될 빈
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
