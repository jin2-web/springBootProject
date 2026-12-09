package com.fastcamp.board.post;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PostRepository extends JpaRepository<Post, Long> {

    // [12차시] 목록을 가져올 때 작성자(member)도 한 번에 → N+1 방지
    @Override
    @EntityGraph(attributePaths = "member")
    Page<Post> findAll(Pageable pageable);

    // [6·13차시] 쿼리 메서드 + 페이징
    @EntityGraph(attributePaths = "member")
    Page<Post> findByMemberId(Long memberId, Pageable pageable);

    // [6·13차시] JPQL + 페이징: 페이징 쿼리에는 count 쿼리가 따로 필요하다
    @EntityGraph(attributePaths = "member")
    @Query(value = """
            select p from Post p
            where p.title like concat('%', :keyword, '%')
               or p.content like concat('%', :keyword, '%')
            """,
           countQuery = """
            select count(p) from Post p
            where p.title like concat('%', :keyword, '%')
               or p.content like concat('%', :keyword, '%')
            """)
    Page<Post> search(@Param("keyword") String keyword, Pageable pageable);

    // [12차시] fetch join: JPQL 로 직접 함께 조회
    @Query("select p from Post p join fetch p.member where p.id = :id")
    Optional<Post> findWithMemberById(@Param("id") Long id);

    @Query("select p from Post p join fetch p.member order by p.id desc")
    List<Post> findAllWithMember();

    boolean existsByMemberId(Long memberId);

    long countByMemberId(Long memberId);
}
