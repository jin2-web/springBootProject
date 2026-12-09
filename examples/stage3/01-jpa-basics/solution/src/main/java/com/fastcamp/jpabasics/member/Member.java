package com.fastcamp.jpabasics.member;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** [3단계 2차시] 엔티티 매핑 기초 */
@Entity
@Table(name = "member")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED) // JPA 가 쓰는 기본 생성자. 외부에서 new Member() 금지
public class Member {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // MySQL AUTO_INCREMENT
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String email;

    @Column(nullable = false, length = 20)
    private String nickname;

    @Enumerated(EnumType.STRING) // "USER" 문자열로 저장 (기본값 ORDINAL 은 0,1 숫자 → 위험)
    @Column(nullable = false, length = 10)
    private Role role;

    public Member(String email, String nickname) {
        this.email = email;
        this.nickname = nickname;
        this.role = Role.USER;
    }

    /** @Setter 대신 의미 있는 이름의 변경 메서드 */
    public void changeNickname(String nickname) {
        this.nickname = nickname;
    }
}
