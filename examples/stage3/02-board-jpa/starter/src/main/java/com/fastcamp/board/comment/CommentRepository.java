package com.fastcamp.board.comment;

import com.fastcamp.board.post.dto.PostCount;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CommentRepository extends JpaRepository<Comment, Long> {

    // TODO [9차시]: 게시글의 댓글 목록을 가져오는 쿼리 메서드를 추가하세요.
    //   9차시:  List<Comment> findByPostIdOrderByIdAsc(Long postId);
    //   13차시: Slice<Comment> findByPostId(Long postId, Pageable pageable); 로 바꾸고 @EntityGraph(attributePaths = "member")

    long countByPostId(Long postId);

    boolean existsByMemberId(Long memberId);

    // [13차시] 여러 게시글의 댓글 수를 쿼리 한 번으로
    @Query("""
            select new com.fastcamp.board.post.dto.PostCount(c.post.id, count(c))
            from Comment c
            where c.post.id in :postIds
            group by c.post.id
            """)
    List<PostCount> countByPostIds(@Param("postIds") List<Long> postIds);
}
