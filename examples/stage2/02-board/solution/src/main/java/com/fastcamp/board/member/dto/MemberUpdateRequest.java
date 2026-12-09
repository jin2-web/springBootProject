package com.fastcamp.board.member.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** [2단계 5·6차시] 회원 정보 수정 요청 DTO (닉네임만 변경 가능) */
public record MemberUpdateRequest(

        @Schema(description = "새 닉네임 (10자 이하)", example = "스프링고수")
        @NotBlank(message = "닉네임은 필수입니다.")
        @Size(max = 10, message = "닉네임은 10자 이하여야 합니다.")
        String nickname) {
}
