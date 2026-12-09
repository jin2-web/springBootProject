package com.fastcamp.board.post.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** [2단계 8차시] 게시글 수정 요청 (PUT: 제목·본문 모두 보낸다) */
public record PostUpdateRequest(

        @Schema(description = "제목 (100자 이하)", example = "스프링 부트 2단계 후기 (수정)")
        @NotBlank(message = "제목은 필수입니다.")
        @Size(max = 100, message = "제목은 100자 이하여야 합니다.")
        String title,

        @Schema(description = "본문", example = "내용을 조금 고쳤습니다.")
        @NotBlank(message = "본문은 필수입니다.")
        String content) {
}
