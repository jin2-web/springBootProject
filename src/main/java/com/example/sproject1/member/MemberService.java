package com.example.sproject1.member;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * [4단계] 서비스 계층 (비즈니스 로직)
 *
 * @Service : 스프링이 이 클래스의 객체를 하나 만들어 관리(= 스프링 빈)합니다.
 *            컨트롤러는 new 로 만들지 않고 스프링에게 "주입"받아 사용합니다.
 *
 * 실제 프로젝트에서는 DB를 쓰지만, 기초 학습용으로 메모리(Map)에 저장합니다.
 * (서버를 재시작하면 데이터가 사라집니다.)
 */
@Service
public class MemberService {

    private final Map<Long, Member> store = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong(0);

    public Member create(MemberRequest request) {
        long id = sequence.incrementAndGet();
        Member member = new Member(id, request.name(), request.age());
        store.put(id, member);
        return member;
    }

    public List<Member> findAll() {
        return new ArrayList<>(store.values());
    }

    public Optional<Member> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    public Optional<Member> update(Long id, MemberRequest request) {
        if (!store.containsKey(id)) {
            return Optional.empty();
        }
        Member updated = new Member(id, request.name(), request.age());
        store.put(id, updated);
        return Optional.of(updated);
    }

    public boolean delete(Long id) {
        return store.remove(id) != null;
    }
}
