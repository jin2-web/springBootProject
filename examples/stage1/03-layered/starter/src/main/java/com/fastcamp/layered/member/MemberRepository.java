package com.fastcamp.layered.member;

import jakarta.annotation.PostConstruct;
import java.util.HashMap;
import java.util.Map;

// TODO 1: 이 클래스가 '저장소 계층' 빈으로 등록되도록 알맞은 애너테이션을 붙이세요.
public class MemberRepository {

    private final Map<Long, String> store = new HashMap<>();

    @PostConstruct // 빈 생성 + 의존성 주입이 끝난 직후 1번 실행
    void init() {
        store.put(1L, "홍길동");
        store.put(2L, "김스프링");
        System.out.println("[MemberRepository] 초기 데이터 준비 완료: " + store.size() + "명");
    }

    // TODO 4: 앱 종료 직전에 "[MemberRepository] 종료: 자원 정리" 를 출력하는 메서드를 추가하세요.
    //   힌트: @PreDestroy (jakarta.annotation 패키지)
    //   확인: IntelliJ 에서 정지(■) 버튼을 눌렀을 때 콘솔에 출력되는지 보세요.

    public String findName(Long id) {
        return store.getOrDefault(id, "손님");
    }
}
