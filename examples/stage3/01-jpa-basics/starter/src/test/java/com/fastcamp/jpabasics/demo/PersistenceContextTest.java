package com.fastcamp.jpabasics.demo;

import static org.assertj.core.api.Assertions.assertThat;

import com.fastcamp.jpabasics.member.Member;
import com.fastcamp.jpabasics.member.MemberRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

/**
 * [3단계 3차시] @DataJpaTest: JPA 관련 빈만 띄우고, 테스트마다 트랜잭션을 걸었다가 끝나면 롤백한다.
 * Boot 4 패키지: org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest
 */
@DataJpaTest
class PersistenceContextTest {

    @Autowired
    TestEntityManager em;

    @Autowired
    MemberRepository memberRepository;

    @Test
    void 같은_트랜잭션에서_같은_id로_두번_조회하면_같은_객체다() {
        Long id = em.persistAndGetId(new Member("kim@fastcamp.com", "김스프링"), Long.class);
        em.flush();
        em.clear();

        Member a = memberRepository.findById(id).orElseThrow(); // SELECT
        Member b = memberRepository.findById(id).orElseThrow(); // 1차 캐시

        assertThat(a).isSameAs(b);
    }

    @Test
    void 영속_엔티티의_값을_바꾸면_save_없이도_UPDATE_된다() {
        Long id = em.persistAndGetId(new Member("lee@fastcamp.com", "이영희"), Long.class);
        em.flush();
        em.clear();

        Member member = memberRepository.findById(id).orElseThrow();
        member.changeNickname("스프링고수"); // save() 호출 없음
        em.flush();                          // 변경 감지 → UPDATE
        em.clear();

        assertThat(memberRepository.findById(id).orElseThrow().getNickname()).isEqualTo("스프링고수");
    }
}
