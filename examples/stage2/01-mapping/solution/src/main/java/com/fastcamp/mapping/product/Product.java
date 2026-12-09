package com.fastcamp.mapping.product;

/**
 * 상품. record 는 JSON 으로 변환될 때 {"id":1,"name":"볼펜","price":1500} 형태가 된다.
 * (2차시 예제는 단순화를 위해 요청·응답에 같은 record 를 쓴다. DTO 분리는 02-board 5차시)
 */
public record Product(Long id, String name, int price) {
}
