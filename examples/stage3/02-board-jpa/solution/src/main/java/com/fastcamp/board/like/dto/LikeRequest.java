package com.fastcamp.board.like.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

/** 좋아요 요청 (4단계에서 memberId 는 로그인 정보로 대체) */
public record LikeRequest(
        @Schema(description = "좋아요를 누르는 회원 id", example = "3")
        @NotNull(message = "회원 id는 필수입니다.")
        Long memberId) {
}
