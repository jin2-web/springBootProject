package com.fastcamp.board.member;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * [3단계 5·6차시] 2단계의 Map 저장소가 인터페이스 선언만으로 바뀌었다.
 * save, findById, findAll, deleteById, existsById, count 는 JpaRepository 가 제공한다.
 */
public interface MemberRepository extends JpaRepository<Member, Long> {

    boolean existsByEmail(String email);       // select ... where email = ? (존재 여부)

    // TODO [6차시]: 이메일로 회원을 찾는 쿼리 메서드 findByEmail 을 추가하세요. (반환 타입: Optional<Member>)
    //              4단계 로그인에서 사용합니다.
}
