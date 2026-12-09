package com.fastcamp.shop.order;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    // http://localhost:8080/orders?item=아메리카노&quantity=2
    // @RequestParam: URL 의 ?item=... 값을 매개변수로 받는다 (2단계에서 자세히)
    @GetMapping("/orders")
    public String order(@RequestParam(defaultValue = "") String item,
                        @RequestParam(defaultValue = "1") int quantity) {
        return orderService.order(item, quantity);
    }
}
