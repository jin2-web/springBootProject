package com.fastcamp.board.comment;

import com.fastcamp.board.comment.dto.CommentCreateRequest;
import com.fastcamp.board.comment.dto.CommentResponse;
import com.fastcamp.board.common.ApiResponse;
import com.fastcamp.board.common.SliceResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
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

    @Operation(summary = "댓글 목록 (Slice)", description = "예: ?page=0&size=5  (작성순)")
    @GetMapping("/api/posts/{postId}/comments")
    public ApiResponse<SliceResponse<CommentResponse>> list(
            @PathVariable Long postId,
            @ParameterObject @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.ASC) Pageable pageable) {
        return ApiResponse.ok(commentService.findByPost(postId, pageable));
    }

    @Operation(summary = "댓글 삭제")
    @DeleteMapping("/api/comments/{commentId}")
    public ResponseEntity<Void> delete(@PathVariable Long commentId) {
        commentService.delete(commentId);
        return ResponseEntity.noContent().build();
    }
}
