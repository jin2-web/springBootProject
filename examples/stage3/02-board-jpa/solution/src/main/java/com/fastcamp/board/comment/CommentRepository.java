package com.fastcamp.board.comment;

import com.fastcamp.board.post.dto.PostCount;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CommentRepository extends JpaRepository<Comment, Long> {

    // [12·13차시] 댓글 + 작성자를 한 번에, Slice 로 무한 스크롤
    @EntityGraph(attributePaths = "member")
    Slice<Comment> findByPostId(Long postId, Pageable pageable);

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
