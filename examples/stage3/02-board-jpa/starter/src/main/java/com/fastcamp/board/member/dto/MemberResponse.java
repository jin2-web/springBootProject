package com.fastcamp.board.member.dto;

import com.fastcamp.board.member.Member;

/**
 * 회원 응답 DTO — password 는 절대 내보내지 않는다
 * TODO [7차시]: Member 가 BaseTimeEntity 를 상속한 뒤 LocalDateTime createdAt 필드를 추가하세요.
 *              (MemberControllerTest 의 new MemberResponse(...) 도 함께 수정)
 */
public record MemberResponse(Long id, String email, String nickname) {

    public static MemberResponse from(Member member) {
        return new MemberResponse(member.getId(), member.getEmail(), member.getNickname());
    }
}
