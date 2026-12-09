package com.fastcamp.board.post;

import static org.assertj.core.api.Assertions.assertThat;

import com.fastcamp.board.config.JpaConfig;
import com.fastcamp.board.member.Member;
import org.hibernate.Hibernate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

/** [3단계 14차시] 리포지토리 슬라이스 테스트 (H2, 테스트마다 롤백) */
@DataJpaTest
@Import(JpaConfig.class) // Auditing(createdAt) 이 동작하도록
class PostRepositoryTest {

    @Autowired
    PostRepository postRepository;

    @Autowired
    TestEntityManager em;

    Member kim;

    @BeforeEach
    void setUp() {
        kim = em.persist(new Member("kim@fastcamp.com", "password123", "김스프링"));
        Member lee = em.persist(new Member("lee@fastcamp.com", "password123", "이자바"));
        for (int i = 1; i <= 12; i++) {
            em.persist(new Post(i % 2 == 0 ? kim : lee, (i % 3 == 0 ? "JPA " : "Spring ") + "글 " + i, "본문 " + i));
        }
        em.flush();
        em.clear();
    }

    @Test
    void 페이징_정렬_조회() {
        Page<Post> page = postRepository.findAll(PageRequest.of(1, 5, Sort.by(Sort.Direction.DESC, "id")));

        assertThat(page.getTotalElements()).isEqualTo(12);
        assertThat(page.getTotalPages()).isEqualTo(3);
        assertThat(page.getNumber()).isEqualTo(1);
        assertThat(page.getContent()).hasSize(5);
        assertThat(page.getContent().get(0).getId()).isGreaterThan(page.getContent().get(1).getId());
    }

    @Test
    void 키워드_검색은_제목과_본문에서_찾고_count도_맞다() {
        Page<Post> page = postRepository.search("JPA", PageRequest.of(0, 10));

        assertThat(page.getTotalElements()).isEqualTo(4); // 3, 6, 9, 12
        assertThat(page.getContent()).allMatch(p -> p.getTitle().contains("JPA"));
    }

    @Test
    void EntityGraph로_조회하면_작성자가_함께_로딩된다() {
        Page<Post> page = postRepository.findByMemberId(kim.getId(), PageRequest.of(0, 10));

        assertThat(page.getTotalElements()).isEqualTo(6);
        assertThat(page.getContent())
                .allMatch(p -> Hibernate.isInitialized(p.getMember())); // 프록시가 아닌 실제 객체
    }
}
