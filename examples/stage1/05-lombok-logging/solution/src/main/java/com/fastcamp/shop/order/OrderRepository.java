package com.fastcamp.shop.order;

import java.util.ArrayList;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

@Slf4j
@Repository
public class OrderRepository {

    private final List<Order> store = new ArrayList<>();
    private long sequence = 0L; // 학습용 단순 구현 (동시 요청은 고려하지 않음)

    public Order save(String item, int quantity) {
        Order order = Order.builder()
                .id(++sequence)
                .item(item)
                .quantity(quantity)
                .build();
        store.add(order);
        log.debug("저장 완료: {}", order); // {} 자리에 order.toString() 이 들어간다
        return order;
    }

    public int count() {
        return store.size();
    }
}
