package com.fastcamp.board.comment.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** 댓글 작성 요청 (4단계에서 authorId 는 로그인 정보로 대체) */
public record CommentCreateRequest(

        @Schema(description = "작성자 회원 id", example = "2")
        @NotNull(message = "작성자 id는 필수입니다.")
        Long authorId,

        @Schema(description = "댓글 내용 (500자 이하)", example = "좋은 글 감사합니다!")
        @NotBlank(message = "댓글 내용은 필수입니다.")
        @Size(max = 500, message = "댓글은 500자 이하여야 합니다.")
        String content) {
}
