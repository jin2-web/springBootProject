package com.fastcamp.board.member;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * [3단계 5·6차시] 2단계의 Map 저장소가 인터페이스 선언만으로 바뀌었다.
 * save, findById, findAll, deleteById, existsById, count 는 JpaRepository 가 제공한다.
 */
public interface MemberRepository extends JpaRepository<Member, Long> {

    boolean existsByEmail(String email);       // select ... where email = ? (존재 여부)

    Optional<Member> findByEmail(String email); // 4단계 로그인에서 사용
}
