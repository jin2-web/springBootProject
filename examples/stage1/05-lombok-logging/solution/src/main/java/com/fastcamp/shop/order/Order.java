package com.fastcamp.shop.order;

import lombok.Builder;
import lombok.Getter;
import lombok.ToString;

/**
 * 주문 정보.
 * - @Getter: 모든 필드의 getter 생성
 * - @Builder: Order.builder().item("커피").quantity(2).build() 형태로 생성
 * - @ToString: 로그에 찍기 좋게 toString 생성
 * (@Setter, @Data 는 값이 아무 데서나 바뀔 수 있어 사용하지 않는다)
 */
@Getter
@Builder
@ToString
public class Order {
    private final Long id;
    private final String item;
    private final int quantity;
}
