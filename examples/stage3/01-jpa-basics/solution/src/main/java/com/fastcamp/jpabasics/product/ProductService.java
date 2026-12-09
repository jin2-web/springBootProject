package com.fastcamp.jpabasics.product;

import jakarta.persistence.EntityManager;
import java.util.LinkedHashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/** [3단계 3차시 실습] 1차 캐시와 변경 감지를 상품으로 확인 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final EntityManager em;

    @Transactional
    public Map<String, Object> createTwoAndCheckCache() {
        Product pen = productRepository.save(new Product("볼펜", 1500));
        productRepository.save(new Product("연필", 500));
        em.flush();
        em.clear(); // 1차 캐시 비우기

        log.info("① 첫 조회 → SELECT");
        Product a = productRepository.findById(pen.getId()).orElseThrow();
        log.info("② 두 번째 조회 → SELECT 없음");
        Product b = productRepository.findById(pen.getId()).orElseThrow();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id", a.getId());
        result.put("status", a.getStatus());
        result.put("sameInstance", a == b);
        return result;
    }

    @Transactional
    public int changePrice(Long id, int price) {
        Product product = productRepository.findById(id).orElseThrow();
        product.changePrice(price); // 변경 감지 → UPDATE
        return product.getPrice();
    }

    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public int changePriceWithoutTransaction(Long id, int price) {
        Product product = productRepository.findById(id).orElseThrow();
        product.changePrice(price); // 준영속 → UPDATE 없음
        return product.getPrice();
    }

    @Transactional(readOnly = true)
    public int findPrice(Long id) {
        return productRepository.findById(id).orElseThrow().getPrice();
    }
}
