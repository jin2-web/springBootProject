package com.fastcamp.shop.order;

/**
 * 주문 정보.
 * TODO 1: Lombok 으로 아래 반복 코드를 줄이세요.
 *   - 생성자·getter·toString 을 지우고 @Getter, @Builder, @ToString 을 붙이기
 *   - OrderRepository 의 new Order(...) 도 Order.builder()...build() 로 바꾸기
 *   - @Setter, @Data 는 사용하지 않는다 (값이 아무 데서나 바뀔 수 있음)
 */
public class Order {
    private final Long id;
    private final String item;
    private final int quantity;

    public Order(Long id, String item, int quantity) {
        this.id = id;
        this.item = item;
        this.quantity = quantity;
    }

    public Long getId() { return id; }
    public String getItem() { return item; }
    public int getQuantity() { return quantity; }

    @Override
    public String toString() {
        return "Order(id=" + id + ", item=" + item + ", quantity=" + quantity + ")";
    }
}
