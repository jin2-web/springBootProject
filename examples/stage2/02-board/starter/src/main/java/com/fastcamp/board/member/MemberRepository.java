package com.fastcamp.board.member;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Repository;

/**
 * [2단계 4차시] 메모리 저장소. 3단계에서 이 클래스만 JpaRepository 로 교체된다.
 */
@Repository
public class MemberRepository {

    private final Map<Long, Member> store = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong();

    public Member save(Member member) {
        if (member.getId() == null) {
            member.assignId(sequence.incrementAndGet());
        }
        store.put(member.getId(), member);
        return member;
    }

    public Optional<Member> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    public List<Member> findAll() {
        return store.values().stream()
                .sorted(Comparator.comparing(Member::getId))
                .toList();
    }

    public boolean existsById(Long id) {
        return store.containsKey(id);
    }

    public boolean existsByEmail(String email) {
        return store.values().stream().anyMatch(m -> m.getEmail().equalsIgnoreCase(email));
    }

    public void deleteById(Long id) {
        store.remove(id);
    }
}
