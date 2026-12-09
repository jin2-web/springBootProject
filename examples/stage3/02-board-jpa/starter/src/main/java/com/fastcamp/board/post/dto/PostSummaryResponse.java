package com.fastcamp.board.post.dto;

import com.fastcamp.board.post.Post;
import java.time.LocalDateTime;

/** [13차시] 게시글 목록용 요약 응답 (본문 제외) */
public record PostSummaryResponse(
        Long id,
        String title,
        Long authorId,
        String authorNickname,
        long commentCount,
        long likeCount,
        LocalDateTime createdAt) {

    public static PostSummaryResponse of(Post post, long commentCount, long likeCount) {
        return new PostSummaryResponse(post.getId(), post.getTitle(),
                post.getMember().getId(), post.getMember().getNickname(),
                commentCount, likeCount, post.getCreatedAt());
    }
}
