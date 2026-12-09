package com.fastcamp.layered.discount;

import org.springframework.stereotype.Service;

@Service
public class PriceService {

    private final DiscountPolicy defaultPolicy;
    // TODO 6-3: @Qualifier("rateDiscountPolicy") 로 RateDiscountPolicy 를 주입받을 필드를 추가하세요.

    public PriceService(DiscountPolicy defaultPolicy) {
        this.defaultPolicy = defaultPolicy;
    }

    public String compare(int price) {
        return "%,d원 상품 → [%s] %,d원".formatted(
                price, defaultPolicy.name(), price - defaultPolicy.discount(price));
    }
}
