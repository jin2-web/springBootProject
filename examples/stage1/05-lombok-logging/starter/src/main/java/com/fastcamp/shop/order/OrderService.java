package com.fastcamp.shop.order;

import org.springframework.stereotype.Service;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    // TODO 5: AppProperties 를 주입받아 응답 맨 앞에 "[패스트 카페]" 처럼 가게 이름을 붙이세요.

    // TODO 2: 직접 작성한 생성자를 지우고 @RequiredArgsConstructor 로 바꾸세요.
    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public String order(String item, int quantity) {
        // TODO 3: 클래스에 @Slf4j 를 붙이고 System.out.println 을 로그로 바꾸세요.
        //   - 요청 상세는 DEBUG, 주문 완료는 INFO, 빈 상품명은 WARN
        //   - 문자열 + 결합 대신 {} 플레이스홀더 사용
        System.out.println("주문 요청 상세: item=" + item + ", quantity=" + quantity);

        if (item == null || item.isBlank()) {
            System.out.println("빈 상품명으로 주문 시도");
            return "상품명을 입력해 주세요.";
        }

        Order saved = orderRepository.save(item, quantity);
        System.out.println("주문 완료: id=" + saved.getId() + ", item=" + saved.getItem());

        return "%s %d잔 주문 완료 (오늘 총 %d건)".formatted(
                saved.getItem(), saved.getQuantity(), orderRepository.count());
    }
}
