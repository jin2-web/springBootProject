package com.fastcamp.board.post;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PostRepository extends JpaRepository<Post, Long> {

    // TODO [12차시]: 게시글 목록 API(GET /api/posts) 의 쿼리 수를 콘솔에서 세어 보세요. (작성자 수만큼 select member ...)
    //   아래처럼 findAll(Pageable) 을 다시 선언하고 @EntityGraph(attributePaths = "member") 를 붙여 해결합니다.
    //   @Override
    //   Page<Post> findAll(Pageable pageable);
    //   → GET /api/demo/n-plus-one/entity-graph 의 queryCount 도 1 이 되는지 확인

    // [6·13차시] 쿼리 메서드 + 페이징  (TODO [12차시]: 여기에도 @EntityGraph 적용)
    Page<Post> findByMemberId(Long memberId, Pageable pageable);

    // TODO [6차시]: 제목 또는 본문에 keyword 가 들어간 게시글을 찾는 search(keyword, pageable) 을 @Query(JPQL)로 작성하세요.
    //   - where p.title like concat('%', :keyword, '%') or p.content like ...
    //   - [13차시] 페이징 쿼리이므로 countQuery 도 함께 지정
    //   - 완성 후 PostService.search() 의 TODO 를 풀어 주세요.

    // [12차시] fetch join: JPQL 로 직접 함께 조회
    @Query("select p from Post p join fetch p.member where p.id = :id")
    Optional<Post> findWithMemberById(@Param("id") Long id);

    @Query("select p from Post p join fetch p.member order by p.id desc")
    List<Post> findAllWithMember();

    boolean existsByMemberId(Long memberId);

    long countByMemberId(Long memberId);
}
