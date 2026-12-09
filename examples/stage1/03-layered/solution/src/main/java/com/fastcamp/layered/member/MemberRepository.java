package com.fastcamp.layered.member;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import java.util.HashMap;
import java.util.Map;
import org.springframework.stereotype.Repository;

/** 창고 관리인: 데이터 저장·조회만 담당 (지금은 메모리 Map, 3단계에서 DB로 교체) */
@Repository
public class MemberRepository {

    private final Map<Long, String> store = new HashMap<>();

    @PostConstruct // 빈 생성 + 의존성 주입이 끝난 직후 1번 실행
    void init() {
        store.put(1L, "홍길동");
        store.put(2L, "김스프링");
        System.out.println("[MemberRepository] 초기 데이터 준비 완료: " + store.size() + "명");
    }

    @PreDestroy // 앱이 종료되기 직전 1번 실행
    void close() {
        System.out.println("[MemberRepository] 종료: 자원 정리");
    }

    public String findName(Long id) {
        return store.getOrDefault(id, "손님");
    }
}
