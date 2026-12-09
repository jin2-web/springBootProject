package com.fastcamp.board.like;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.fastcamp.board.config.JpaConfig;
import com.fastcamp.board.member.Member;
import com.fastcamp.board.post.Post;
import com.fastcamp.board.post.dto.PostCount;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;

/** [3단계 10·14차시] 좋아요 유니크 제약과 집계 쿼리 테스트 */
@DataJpaTest
@Import(JpaConfig.class)
class PostLikeRepositoryTest {

    @Autowired
    PostLikeRepository postLikeRepository;

    @Autowired
    TestEntityManager em;

    @Test
    void 같은_회원이_같은_글에_두번_좋아요하면_유니크_제약_위반() {
        Member member = em.persist(new Member("kim@fastcamp.com", "password123", "김스프링"));
        Post post = em.persist(new Post(member, "제목", "본문"));
        postLikeRepository.saveAndFlush(new PostLike(post, member));

        assertThatThrownBy(() -> postLikeRepository.saveAndFlush(new PostLike(post, member)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void 여러_게시글의_좋아요_수를_한번에_센다() {
        Member a = em.persist(new Member("a@fastcamp.com", "password123", "에이"));
        Member b = em.persist(new Member("b@fastcamp.com", "password123", "비"));
        Post p1 = em.persist(new Post(a, "글1", "본문"));
        Post p2 = em.persist(new Post(a, "글2", "본문"));
        Post p3 = em.persist(new Post(a, "글3", "본문"));
        em.persist(new PostLike(p1, a));
        em.persist(new PostLike(p1, b));
        em.persist(new PostLike(p2, b));
        em.flush();

        List<PostCount> counts = postLikeRepository.countByPostIds(List.of(p1.getId(), p2.getId(), p3.getId()));

        assertThat(counts).containsExactlyInAnyOrder(new PostCount(p1.getId(), 2L), new PostCount(p2.getId(), 1L));
    }
}
