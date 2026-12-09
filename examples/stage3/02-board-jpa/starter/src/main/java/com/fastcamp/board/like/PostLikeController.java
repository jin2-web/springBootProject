package com.fastcamp.board.like;

import com.fastcamp.board.common.ApiResponse;
import com.fastcamp.board.like.dto.LikeRequest;
import com.fastcamp.board.like.dto.LikeResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** [3단계 10차시] 좋아요 API */
@Tag(name = "좋아요", description = "좋아요 API")
@RestController
@RequestMapping("/api/posts/{postId}/likes")
@RequiredArgsConstructor
public class PostLikeController {

    private final PostLikeService postLikeService;

    @Operation(summary = "좋아요", description = "이미 눌렀으면 409 ALREADY_LIKED")
    @PostMapping
    public ResponseEntity<ApiResponse<LikeResponse>> like(@PathVariable Long postId,
                                                          @Valid @RequestBody LikeRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(postLikeService.like(postId, request.memberId())));
    }

    // TODO [10차시]: DELETE /api/posts/{postId}/likes?memberId=3 → 204 No Content
    //   (DELETE 는 본문을 보내지 않는 것이 관례라 memberId 를 쿼리 파라미터로 받는다: @RequestParam)
}
