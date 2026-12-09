package com.fastcamp.board.post.dto;

import com.fastcamp.board.post.Post;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** [2단계 8차시] 게시글 작성 요청 (4단계에서 authorId 는 로그인 정보로 대체된다) */
public record PostCreateRequest(

        @Schema(description = "작성자 회원 id", example = "1")
        @NotNull(message = "작성자 id는 필수입니다.")
        Long authorId,

        @Schema(description = "제목 (100자 이하)", example = "스프링 부트 2단계 후기")
        @NotBlank(message = "제목은 필수입니다.")
        @Size(max = 100, message = "제목은 100자 이하여야 합니다.")
        String title,

        @Schema(description = "본문", example = "REST API 를 직접 만들어 보니 재미있네요.")
        @NotBlank(message = "본문은 필수입니다.")
        String content) {

    public Post toEntity() {
        return new Post(authorId, title, content);
    }
}
