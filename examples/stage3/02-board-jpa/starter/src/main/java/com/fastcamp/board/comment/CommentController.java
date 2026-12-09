package com.fastcamp.board.comment;

import com.fastcamp.board.comment.dto.CommentCreateRequest;
import com.fastcamp.board.comment.dto.CommentResponse;
import com.fastcamp.board.common.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/** [3단계 9차시] 댓글 API */
@Tag(name = "댓글", description = "댓글 API")
@RestController
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    @Operation(summary = "댓글 작성")
    @PostMapping("/api/posts/{postId}/comments")
    public ResponseEntity<ApiResponse<CommentResponse>> create(@PathVariable Long postId,
                                                               @Valid @RequestBody CommentCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(commentService.create(postId, request)));
    }

    // TODO [9차시]: GET /api/posts/{postId}/comments → 200 + ApiResponse<List<CommentResponse>>
    //   [13차시] @ParameterObject @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.ASC) Pageable 추가,
    //            반환 타입을 ApiResponse<SliceResponse<CommentResponse>> 로 → ?page=0&size=5 로 확인

    // TODO [9차시]: DELETE /api/comments/{commentId} → 204 No Content
}
