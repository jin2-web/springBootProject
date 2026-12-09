package com.fastcamp.mapping.product;

import java.net.URI;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * [2단계 2·3차시] 요청 매핑, ResponseEntity, 파라미터 바인딩 실습.
 * 학습용으로 저장소 역할(Map)까지 컨트롤러에 넣었다. 계층 분리는 02-board 에서 한다.
 */
@RestController
@RequestMapping("/api/products") // 이 클래스의 모든 URI 앞에 붙는 공통 경로
public class ProductController {

    // 여러 요청(스레드)이 동시에 접근해도 안전한 Map 과 숫자 생성기
    private final Map<Long, Product> store = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong();

    // '외화 1단위 = 몇 원'으로 단순화한 환율표
    private static final Map<String, Double> KRW_PER_UNIT = Map.of("USD", 1400.0, "JPY", 9.0, "EUR", 1500.0);

    public ProductController() {
        // 시연용 초기 데이터
        save("볼펜", 1500);
        save("만년필", 35000);
        save("연필", 500);
    }

    private Product save(String name, int price) {
        Long id = sequence.incrementAndGet();
        Product product = new Product(id, name, price);
        store.put(id, product);
        return product;
    }

    // ===== 2차시: 요청 매핑과 ResponseEntity =====

    // GET /api/products
    // TODO [3차시-2]: ?sort=price 를 받으면 가격 낮은 순으로 정렬해 반환하세요.
    //   힌트: @RequestParam(required = false) String sort, Comparator.comparingInt(Product::price)
    @GetMapping
    public List<Product> list() {
        List<Product> result = new ArrayList<>(store.values());
        result.sort(Comparator.comparing(Product::id));
        return result; // List → JSON 배열
    }

    // GET /api/products/1
    @GetMapping("/{id}")
    public ResponseEntity<Product> get(@PathVariable Long id) {
        Product product = store.get(id);
        if (product == null) {
            return ResponseEntity.notFound().build(); // 404
        }
        return ResponseEntity.ok(product);            // 200
    }

    // POST /api/products   Body: {"name":"샤프","price":3000}
    @PostMapping
    public ResponseEntity<Product> create(@RequestBody Product request) {
        Product saved = save(request.name(), request.price()); // 요청의 id 는 무시
        return ResponseEntity
                .created(URI.create("/api/products/" + saved.id())) // 201 + Location 헤더
                .body(saved);
    }

    // TODO [2차시]: PUT /api/products/{id} 로 상품 이름·가격을 수정하는 API 를 만드세요.
    //   - 없는 id 면 404 (ResponseEntity.notFound().build())
    //   - record 는 값을 바꿀 수 없으므로 new Product(id, 새이름, 새가격) 으로 만들어 store 에 다시 put
    //   - 성공하면 200 + 수정된 상품

    // DELETE /api/products/1
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        store.remove(id);
        return ResponseEntity.noContent().build(); // 204: 성공, 응답 바디 없음
    }

    // ===== 3차시: 파라미터 바인딩 =====

    // GET /api/products/search?keyword=펜&minPrice=1000
    // TODO [3차시-1]: maxPrice(선택) 파라미터를 추가해 그 가격 이하만 반환하세요.
    //   힌트: 선택값이므로 int 대신 null 이 가능한 Integer 를 쓰고 required = false
    @GetMapping("/search")
    public List<Product> search(@RequestParam(required = false) String keyword,
                                @RequestParam(defaultValue = "0") int minPrice) {
        return store.values().stream()
                .filter(p -> keyword == null || p.name().contains(keyword))
                .filter(p -> p.price() >= minPrice)
                .sorted(Comparator.comparing(Product::id))
                .toList();
    }

    // GET /api/products/1/price-in?currency=USD   (헤더 X-Client-Version: 1.0 선택)
    @GetMapping("/{id}/price-in")
    public ResponseEntity<Map<String, Object>> priceIn(
            @PathVariable Long id,                                   // 경로에서
            @RequestParam String currency,                           // 쿼리스트링에서 (필수 → 없으면 400)
            @RequestHeader(value = "X-Client-Version", defaultValue = "unknown") String clientVersion) { // 헤더에서

        Product product = store.get(id);
        Double rate = KRW_PER_UNIT.get(currency.toUpperCase());
        if (product == null) {
            return ResponseEntity.notFound().build();
        }
        if (rate == null) {
            return ResponseEntity.badRequest().build(); // 지원하지 않는 통화
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("productId", id);
        result.put("name", product.name());
        result.put("priceKrw", product.price());
        result.put("currency", currency.toUpperCase());
        result.put("converted", Math.round(product.price() / rate * 100) / 100.0); // 소수 둘째 자리
        result.put("clientVersion", clientVersion);
        return ResponseEntity.ok(result);
    }
}
