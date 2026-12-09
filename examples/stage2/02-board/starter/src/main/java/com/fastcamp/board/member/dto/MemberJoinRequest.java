package com.fastcamp.board.member.dto;

import com.fastcamp.board.member.Member;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * [2단계 5·6차시] 회원 가입 요청 DTO + 입력값 검증
 * TODO [8차시]: 각 필드에 @Schema(description = "...", example = "...") 를 붙여
 *               Swagger UI 에 예시 값이 보이게 하세요. (io.swagger.v3.oas.annotations.media.Schema)
 */
public record MemberJoinRequest(

        @NotBlank(message = "이메일은 필수입니다.")
        @Email(message = "이메일 형식이 아닙니다.")
        String email,

        @NotBlank(message = "비밀번호는 필수입니다.")
        @Size(min = 8, max = 20, message = "비밀번호는 8~20자여야 합니다.")
        String password,

        @NotBlank(message = "닉네임은 필수입니다.")
        @Size(max = 10, message = "닉네임은 10자 이하여야 합니다.")
        String nickname) {

    public Member toEntity() {
        return new Member(email, password, nickname);
    }
}
