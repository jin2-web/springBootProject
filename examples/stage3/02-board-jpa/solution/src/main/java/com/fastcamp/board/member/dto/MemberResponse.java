package com.fastcamp.board.member.dto;

import com.fastcamp.board.member.Member;
import java.time.LocalDateTime;

/** 회원 응답 DTO — password 는 절대 내보내지 않는다 */
public record MemberResponse(Long id, String email, String nickname, LocalDateTime createdAt) {

    public static MemberResponse from(Member member) {
        return new MemberResponse(member.getId(), member.getEmail(), member.getNickname(), member.getCreatedAt());
    }
}
