package com.fastcamp.board.member;

import lombok.Getter;

/**
 * [2단계 4차시] 회원 도메인.
 * - @Setter 대신 의미 있는 메서드(changeNickname)로만 값을 바꾼다.
 * - 3단계에서 @Entity 로 바뀐다.
 */
@Getter
public class Member {

    private Long id;
    private final String email;
    private final String password; // 지금은 평문 저장, 4단계에서 암호화
    private String nickname;

    public Member(String email, String password, String nickname) {
        this.email = email;
        this.password = password;
        this.nickname = nickname;
    }

    void assignId(Long id) { // 같은 패키지의 MemberRepository 만 호출
        this.id = id;
    }

    public void changeNickname(String nickname) {
        this.nickname = nickname;
    }
}
