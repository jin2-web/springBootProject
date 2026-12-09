package com.fastcamp.jpabasics.product;

import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * [3단계 3차시 실습]
 *   POST  /demo/products/cache-check                   상품 2개 저장 후 1차 캐시 확인
 *   PATCH /demo/products/1/price?value=2000            변경 감지 O
 *   PATCH /demo/products/1/price-no-tx?value=9999      변경 감지 X
 */
@RestController
@RequestMapping("/demo/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @PostMapping("/cache-check")
    public Map<String, Object> cacheCheck() {
        return productService.createTwoAndCheckCache();
    }

    @PatchMapping("/{id}/price")
    public Map<String, Object> changePrice(@PathVariable Long id, @RequestParam int value) {
        return Map.of("returned", productService.changePrice(id, value), "inDb", productService.findPrice(id));
    }

    @PatchMapping("/{id}/price-no-tx")
    public Map<String, Object> changePriceNoTx(@PathVariable Long id, @RequestParam int value) {
        return Map.of("returned", productService.changePriceWithoutTransaction(id, value),
                "inDb", productService.findPrice(id));
    }
}
