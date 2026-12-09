package com.fastcamp.layered.discount;

import org.springframework.stereotype.Component;

@Component // 빈 이름은 클래스명의 첫 글자를 소문자로: "rateDiscountPolicy"
public class RateDiscountPolicy implements DiscountPolicy {
    @Override
    public int discount(int price) {
        return price * 10 / 100; // 10% 할인
    }

    @Override
    public String name() {
        return "정률 10% 할인";
    }
}
