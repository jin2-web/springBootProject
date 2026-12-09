package com.fastcamp.jpabasics.product;

/**
 * [3단계 2·3차시 실습] 상품
 *
 * TODO [2차시]: 이 클래스를 엔티티로 매핑하세요.
 *   - @Entity, @Getter, @NoArgsConstructor(access = AccessLevel.PROTECTED)
 *   - id: @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
 *   - name: 필수, 50자   → @Column(nullable = false, length = 50)
 *   - price: 필수
 *   - status: ProductStatus 를 문자열로 저장 → @Enumerated(EnumType.STRING)
 *   - 실행 후 콘솔의 create table product (...) 로그에서 제약 조건 확인
 *   - (실험) EnumType.ORDINAL 로 바꿔 저장해 보고 DB 값을 확인한 뒤 STRING 으로 되돌리기
 *
 * TODO [3차시]: ProductRepository(JpaRepository<Product, Long>) 와 ProductService 를 만들어
 *   1) 상품 2개 저장 → em.flush(); em.clear(); → 같은 상품을 두 번 조회 → SELECT 가 몇 번 나가는지 확인
 *   2) 가격 변경 메서드를 @Transactional 유무로 각각 실행해 UPDATE 가 나가는지 비교
 *   (참고: demo/PersistenceContextDemo 가 회원으로 같은 실험을 하는 코드)
 */
public class Product {

    private Long id;
    private String name;
    private int price;
    private ProductStatus status;

    public Product(String name, int price) {
        this.name = name;
        this.price = price;
        this.status = ProductStatus.ON_SALE;
    }

    public void changePrice(int price) {
        this.price = price;
    }
}
