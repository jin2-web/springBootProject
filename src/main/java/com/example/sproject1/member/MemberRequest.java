package com.example.sproject1.member;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

/**
 * 회원 등록/수정 시 클라이언트가 보내는 요청 데이터
 * 검증 애노테이션을 붙이면 컨트롤러에서 @Valid 로 자동 검사됩니다.
 */
public record MemberRequest(
        @NotBlank(message = "이름은 필수입니다.")
        String name,

        @Min(value = 0, message = "나이는 0 이상이어야 합니다.")
        @Max(value = 150, message = "나이는 150 이하여야 합니다.")
        int age
) {
}
