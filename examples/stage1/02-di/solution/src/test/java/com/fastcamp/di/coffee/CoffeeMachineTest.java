package com.fastcamp.di.coffee;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

/**
 * 생성자 주입의 장점을 보여 주는 테스트 (스프링 없이 순수 자바로 실행 → 빠르다).
 * 테스트 코드는 5단계에서 자세히 배운다.
 */
class CoffeeMachineTest {

    @Test
    void 생성자_주입은_가짜_원두로_쉽게_바꿔_끼울_수_있다() {
        CoffeeBean fakeBean = () -> "테스트용"; // 인터페이스를 람다로 간단히 구현
        CoffeeMachine machine = new CoffeeMachine(fakeBean);

        assertThat(machine.brew()).isEqualTo("테스트용 커피 완성!");
    }

    @Test
    void 필드_주입은_스프링_없이_만들면_NPE가_난다() {
        FieldInjectionCoffeeMachine machine = new FieldInjectionCoffeeMachine();

        assertThatThrownBy(machine::brew).isInstanceOf(NullPointerException.class);
    }
}
