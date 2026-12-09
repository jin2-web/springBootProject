package com.fastcamp.shop.order;

import com.fastcamp.shop.AppProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j                   // private static final Logger log = ... 를 자동 생성
@Service
@RequiredArgsConstructor // final 필드를 받는 생성자를 자동 생성 → 생성자 주입
public class OrderService {

    private final OrderRepository orderRepository;
    private final AppProperties props;

    public String order(String item, int quantity) {
        log.debug("주문 요청 상세: item={}, quantity={}", item, quantity);

        if (item == null || item.isBlank()) {
            log.warn("빈 상품명으로 주문 시도");
            return "상품명을 입력해 주세요.";
        }

        Order saved = orderRepository.save(item, quantity);
        log.info("주문 완료: id={}, item={}", saved.getId(), saved.getItem());

        return "[%s] %s %d잔 주문 완료 (오늘 총 %d건)".formatted(
                props.shopName(), saved.getItem(), saved.getQuantity(), orderRepository.count());
    }
}
