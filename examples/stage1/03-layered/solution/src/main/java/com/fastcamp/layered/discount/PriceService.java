package com.fastcamp.layered.discount;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

@Service
public class PriceService {

    private final DiscountPolicy defaultPolicy; // @Primary → FixDiscountPolicy
    private final DiscountPolicy ratePolicy;    // @Qualifier 로 콕 집어 선택

    public PriceService(DiscountPolicy defaultPolicy,
                        @Qualifier("rateDiscountPolicy") DiscountPolicy ratePolicy) {
        this.defaultPolicy = defaultPolicy;
        this.ratePolicy = ratePolicy;
    }

    public String compare(int price) {
        return "%,d원 상품 → [%s] %,d원 / [%s] %,d원".formatted(
                price,
                defaultPolicy.name(), price - defaultPolicy.discount(price),
                ratePolicy.name(), price - ratePolicy.discount(price));
    }
}
