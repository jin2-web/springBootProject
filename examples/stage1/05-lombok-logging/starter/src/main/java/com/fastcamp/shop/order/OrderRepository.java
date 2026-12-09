package com.fastcamp.shop.order;

import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Repository;

@Repository
public class OrderRepository {

    private final List<Order> store = new ArrayList<>();
    private long sequence = 0L; // 학습용 단순 구현 (동시 요청은 고려하지 않음)

    public Order save(String item, int quantity) {
        Order order = new Order(++sequence, item, quantity);
        store.add(order);
        System.out.println("저장 완료: " + order); // TODO 3: log.debug("저장 완료: {}", order) 로 바꾸기
        return order;
    }

    public int count() {
        return store.size();
    }
}
