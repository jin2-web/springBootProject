package com.fastcamp.board.post.dto;

import com.fastcamp.board.post.Post;
import java.time.LocalDateTime;

/** [2단계 8차시] 게시글 응답 DTO — 작성자 닉네임을 함께 내려준다 */
public record PostResponse(
        Long id,
        String title,
        String content,
        Long authorId,
        String authorNickname,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {

    public static PostResponse of(Post post, String authorNickname) {
        return new PostResponse(post.getId(), post.getTitle(), post.getContent(),
                post.getAuthorId(), authorNickname, post.getCreatedAt(), post.getUpdatedAt());
    }
}
