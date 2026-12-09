package com.fastcamp.jpabasics.demo;

import com.fastcamp.jpabasics.member.Member;
import jakarta.persistence.EntityManager;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * [3단계 3차시] 영속성 컨텍스트 시연.
 * 각 메서드를 실행하며 콘솔의 SQL 로그가 '언제' 찍히는지 관찰한다.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PersistenceContextDemo {

    private final EntityManager em; // 영속성 컨텍스트를 다루는 JPA 의 핵심 객체

    @Transactional
    public Long createMember(String email, String nickname) {
        Member member = new Member(email, nickname); // 비영속(new)
        em.persist(member);                          // 영속(managed)
        // IDENTITY 전략은 id 를 DB 가 만들어 주므로 persist 하는 즉시 INSERT 가 실행된다 (쓰기 지연의 예외)
        log.info("persist 완료, id = {}", member.getId());
        return member.getId();
    }

    @Transactional(readOnly = true)
    public Map<String, Object> firstLevelCache(Long id) {
        em.clear(); // 1차 캐시를 비우고 시작

        log.info("① 첫 번째 조회 → DB 에 SELECT");
        Member a = find(id);

        log.info("② 두 번째 조회 → SELECT 없음 (1차 캐시에서 꺼냄)");
        Member b = find(id);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("nickname", a.getNickname());
        result.put("sameInstance", a == b); // 같은 트랜잭션 안에서는 같은 객체 (동일성 보장)
        return result;
    }

    @Transactional
    public String changeNickname(Long id, String nickname) {
        Member member = find(id);
        member.changeNickname(nickname); // save() 를 부르지 않는다
        log.info("값만 변경했다. 메서드가 끝나며 commit 될 때 변경 감지로 UPDATE 가 실행된다");
        return member.getNickname();
    }

    // 시연용: 트랜잭션 없이 실행 (NOT_SUPPORTED)
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public String changeNicknameWithoutTransaction(Long id, String nickname) {
        Member member = find(id);         // 조회가 끝나자마자 영속성 컨텍스트가 닫힌다 → 준영속(detached)
        member.changeNickname(nickname);  // 준영속 객체의 값만 바뀜 → UPDATE 없음
        log.info("트랜잭션이 없어 변경 감지가 동작하지 않는다 (UPDATE 로그 없음)");
        return member.getNickname();
    }

    @Transactional(readOnly = true)
    public Map<String, Object> findMember(Long id) {
        Member member = find(id);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id", member.getId());
        result.put("email", member.getEmail());
        result.put("nickname", member.getNickname());
        result.put("role", member.getRole());
        return result;
    }

    private Member find(Long id) {
        Member member = em.find(Member.class, id);
        if (member == null) {
            throw new NoSuchElementException("회원이 없습니다. id=" + id);
        }
        return member;
    }
}
