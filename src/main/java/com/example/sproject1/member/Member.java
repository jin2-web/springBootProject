package com.example.sproject1.member;

/**
 * [3단계] 도메인(데이터) 클래스
 *
 * record : 필드, 생성자, getter, equals/hashCode, toString 을 자동으로 만들어 주는 자바 문법 (자바 16부터 정식 기능, 자바 17에서 사용 가능)
 * JSON 변환 시 {"id":1, "name":"철수", "age":20} 형태가 됩니다.
 */
public record Member(Long id, String name, int age) {
}
