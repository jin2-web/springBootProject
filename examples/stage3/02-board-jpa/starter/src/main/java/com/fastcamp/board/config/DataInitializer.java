package com.fastcamp.board.config;

import com.fastcamp.board.like.PostLike;
import com.fastcamp.board.like.PostLikeRepository;
import com.fastcamp.board.member.Member;
import com.fastcamp.board.member.MemberRepository;
import com.fastcamp.board.post.Post;
import com.fastcamp.board.post.PostRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * [3단계 12·13차시] 페이징·N+1 실습용 더미 데이터.
 * app.init-data=true 이고 회원이 한 명도 없을 때만 실행된다.
 * 회원 5명, 게시글 30개(작성자 5명이 번갈아), 댓글 0~3개, 좋아요 0~4개
 */
@Slf4j
@Component
@ConditionalOnProperty(name = "app.init-data", havingValue = "true")
@RequiredArgsConstructor
public class DataInitializer implements ApplicationRunner {

    private static final String[] TOPICS = {"Spring Boot", "JPA", "REST API", "Docker", "Java"};

    private final MemberRepository memberRepository;
    private final PostRepository postRepository;
    private final PostLikeRepository postLikeRepository;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (memberRepository.count() > 0) {
            return;
        }
        List<Member> members = memberRepository.saveAll(List.of(
                new Member("kim@fastcamp.com", "password123", "김스프링"),
                new Member("lee@fastcamp.com", "password123", "이자바"),
                new Member("park@fastcamp.com", "password123", "박디비"),
                new Member("choi@fastcamp.com", "password123", "최도커"),
                new Member("jung@fastcamp.com", "password123", "정레스트")));

        for (int i = 1; i <= 30; i++) {
            Member author = members.get(i % members.size());
            String topic = TOPICS[i % TOPICS.length];
            Post post = new Post(author, topic + " 공부 기록 #" + i, topic + "를 공부하며 정리한 " + i + "번째 글입니다.");
            for (int c = 0; c < i % 4; c++) {
                post.addComment(members.get((i + c + 1) % members.size()), "댓글 " + (c + 1) + " - 잘 읽었습니다!");
            }
            postRepository.save(post); // 댓글은 cascade 로 함께 저장
            for (int m = 0; m < i % 5; m++) {
                postLikeRepository.save(new PostLike(post, members.get(m)));
            }
        }
        log.info("더미 데이터 생성 완료: 회원 {}명, 게시글 {}개", memberRepository.count(), postRepository.count());
    }
}
