package com.fastcamp.board.comment.dto;

import com.fastcamp.board.comment.Comment;
import java.time.LocalDateTime;

public record CommentResponse(
        Long id,
        Long postId,
        Long authorId,
        String authorNickname,
        String content,
        LocalDateTime createdAt) {

    public static CommentResponse from(Comment comment) {
        return new CommentResponse(comment.getId(), comment.getPost().getId(),
                comment.getMember().getId(), comment.getMember().getNickname(),
                comment.getContent(), comment.getCreatedAt());
    }
}
