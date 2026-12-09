package com.fastcamp.layered.discount;

// TODO 6: 같은 타입 빈이 2개일 때의 충돌을 경험하고 해결하세요.
//   1) 이 클래스에도 @Component 를 붙이고 실행 → NoUniqueBeanDefinitionException 메시지를 읽어 보기
//   2) FixDiscountPolicy 에 @Primary 를 붙여 기본 빈으로 지정
//   3) PriceService 에서 @Qualifier("rateDiscountPolicy") 로 이 빈도 함께 주입받아
//      /price 응답에 두 정책의 결과가 모두 나오게 만들기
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
