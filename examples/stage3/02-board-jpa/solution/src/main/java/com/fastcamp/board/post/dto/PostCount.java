package com.fastcamp.board.post.dto;

/** [13차시] 게시글별 개수 집계 결과 (JPQL select new 로 생성) */
public record PostCount(Long postId, Long count) {
}
