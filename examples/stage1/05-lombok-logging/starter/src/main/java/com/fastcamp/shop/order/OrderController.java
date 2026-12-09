package com.fastcamp.shop.order;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class OrderController {

    private final OrderService orderService;

    // TODO 2: 이 생성자도 @RequiredArgsConstructor 로 바꾸세요.
    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // http://localhost:8080/orders?item=아메리카노&quantity=2
    // @RequestParam: URL 의 ?item=... 값을 매개변수로 받는다 (2단계에서 자세히)
    @GetMapping("/orders")
    public String order(@RequestParam(defaultValue = "") String item,
                        @RequestParam(defaultValue = "1") int quantity) {
        return orderService.order(item, quantity);
    }
}
