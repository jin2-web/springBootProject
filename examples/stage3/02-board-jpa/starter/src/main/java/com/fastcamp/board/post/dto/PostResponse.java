package com.fastcamp.board.post.dto;

import com.fastcamp.board.post.Post;
import java.time.LocalDateTime;

/** 게시글 상세 응답 */
public record PostResponse(
        Long id,
        String title,
        String content,
        Long authorId,
        String authorNickname,
        long commentCount,
        long likeCount,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {

    /** 트랜잭션 안에서 호출해야 한다 (post.getMember() 지연 로딩) */
    public static PostResponse of(Post post, long commentCount, long likeCount) {
        return new PostResponse(post.getId(), post.getTitle(), post.getContent(),
                post.getMember().getId(), post.getMember().getNickname(),
                commentCount, likeCount, post.getCreatedAt(), post.getUpdatedAt());
    }
}
