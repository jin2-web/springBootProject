package com.fastcamp.board.demo;

import com.fastcamp.board.post.Post;
import com.fastcamp.board.post.PostRepository;
import jakarta.persistence.EntityManagerFactory;
import java.util.List;
import java.util.function.Supplier;
import lombok.RequiredArgsConstructor;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * [3단계 12차시] N+1 시연. 같은 결과(게시글 제목 + 작성자 닉네임)를 세 가지 방법으로 만들고
 * 실행된 SQL 개수(queryCount)를 비교한다. (hibernate.generate_statistics: true 필요)
 */
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class NPlusOneDemoService {

    private static final Sort LATEST = Sort.by(Sort.Direction.DESC, "id");

    private final PostRepository postRepository;
    private final EntityManagerFactory entityManagerFactory;

    public record DemoResult(String method, long queryCount, int postCount, List<String> sample) {
    }

    /** ❌ findAll() 후 post.getMember().getNickname() → 작성자 수만큼 SELECT 추가 */
    public DemoResult naive() {
        return measure("findAll(Sort) + 지연 로딩", () -> postRepository.findAll(LATEST));
    }

    /** ✅ fetch join: JPQL 에서 join fetch p.member */
    public DemoResult fetchJoin() {
        return measure("@Query join fetch", postRepository::findAllWithMember);
    }

    /** ✅ @EntityGraph(attributePaths = "member") */
    public DemoResult entityGraph() {
        return measure("@EntityGraph", () -> postRepository.findAll(PageRequest.of(0, 1000, LATEST)).getContent());
    }

    private DemoResult measure(String method, Supplier<List<Post>> query) {
        Statistics stats = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
        stats.clear();

        List<Post> posts = query.get();
        List<String> rows = posts.stream()
                .map(p -> p.getTitle() + " - " + p.getMember().getNickname()) // 여기서 지연 로딩 발생 여부가 갈린다
                .toList();

        return new DemoResult(method, stats.getPrepareStatementCount(), posts.size(),
                rows.subList(0, Math.min(5, rows.size())));
    }
}
