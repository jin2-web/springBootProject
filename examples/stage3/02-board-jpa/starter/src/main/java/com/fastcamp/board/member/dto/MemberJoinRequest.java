package com.fastcamp.board.member.dto;

import com.fastcamp.board.member.Member;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** [2단계 5·6차시] 회원 가입 요청 DTO + 입력값 검증 */
public record MemberJoinRequest(

        @Schema(description = "이메일", example = "kim@fastcamp.com")
        @NotBlank(message = "이메일은 필수입니다.")
        @Email(message = "이메일 형식이 아닙니다.")
        String email,

        @Schema(description = "비밀번호 (8~20자)", example = "password123")
        @NotBlank(message = "비밀번호는 필수입니다.")
        @Size(min = 8, max = 20, message = "비밀번호는 8~20자여야 합니다.")
        String password,

        @Schema(description = "닉네임 (10자 이하)", example = "김스프링")
        @NotBlank(message = "닉네임은 필수입니다.")
        @Size(max = 10, message = "닉네임은 10자 이하여야 합니다.")
        String nickname) {

    public Member toEntity() {
        return new Member(email, password, nickname);
    }
}
