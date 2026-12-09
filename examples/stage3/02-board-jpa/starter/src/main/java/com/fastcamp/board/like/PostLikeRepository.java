package com.fastcamp.board.like;

import com.fastcamp.board.post.dto.PostCount;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PostLikeRepository extends JpaRepository<PostLike, Long> {

    boolean existsByPostIdAndMemberId(Long postId, Long memberId);

    Optional<PostLike> findByPostIdAndMemberId(Long postId, Long memberId);

    long countByPostId(Long postId);

    boolean existsByMemberId(Long memberId);

    @Query("""
            select new com.fastcamp.board.post.dto.PostCount(pl.post.id, count(pl))
            from PostLike pl
            where pl.post.id in :postIds
            group by pl.post.id
            """)
    List<PostCount> countByPostIds(@Param("postIds") List<Long> postIds);

    // [6차시] 벌크 삭제: 영속성 컨텍스트를 거치지 않고 DELETE 한 번
    @Modifying
    @Query("delete from PostLike pl where pl.post.id = :postId")
    int deleteByPostId(@Param("postId") Long postId);
}
