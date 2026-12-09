package com.fastcamp.board.member;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * [3단계 5·7차시] 회원 엔티티.
 * 2단계의 메모리용 assignId() 는 사라지고, id 는 DB(AUTO_INCREMENT)가 만든다.
 */
@Entity
@Table(name = "member")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
// TODO [7차시]: Post 처럼 BaseTimeEntity 를 상속해 createdAt·updatedAt 이 자동 기록되게 하세요.
//   ⚠️ 이미 회원 데이터가 있는 DB 에서 실행하면 콘솔에 아래 경고가 뜨고 회원 API 가 500 이 난다.
//      Error executing DDL "alter table member add column created_at datetime(6) not null"
//      ... Incorrect datetime value: '0000-00-00 00:00:00'
//   → 기존 행에 넣을 값이 없어서다. 앱을 끄고 이 폴더에서 docker compose down -v 로 DB 를 비운 뒤 다시 실행
//     (더미 데이터는 자동으로 다시 생긴다). 운영에서는 이런 변경을 Flyway 같은 마이그레이션 도구로 한다.
public class Member {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String email;

    @Column(nullable = false, length = 100)
    private String password; // 지금은 평문, 4단계에서 암호화

    @Column(nullable = false, length = 20)
    private String nickname;

    public Member(String email, String password, String nickname) {
        this.email = email;
        this.password = password;
        this.nickname = nickname;
    }

    public void changeNickname(String nickname) {
        this.nickname = nickname;
    }
}
