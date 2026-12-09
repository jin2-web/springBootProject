package com.fastcamp.board.post;

import com.fastcamp.board.common.ApiResponse;
import com.fastcamp.board.post.dto.PostCreateRequest;
import com.fastcamp.board.post.dto.PostResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** [2단계 8차시] 게시글 API */
@Tag(name = "게시글", description = "게시글 CRUD API")
@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;

    @Operation(summary = "게시글 작성")
    @PostMapping
    public ResponseEntity<ApiResponse<PostResponse>> create(@Valid @RequestBody PostCreateRequest request) {
        PostResponse response = postService.create(request);
        return ResponseEntity.created(URI.create("/api/posts/" + response.id()))
                .body(ApiResponse.ok(response));
    }

    @Operation(summary = "게시글 목록·검색", description = "authorId, keyword 로 필터링 (둘 다 선택, 최신순)")
    @GetMapping
    public ApiResponse<List<PostResponse>> list(@RequestParam(required = false) Long authorId,
                                                @RequestParam(required = false) String keyword) {
        return ApiResponse.ok(postService.search(authorId, keyword));
    }

    @Operation(summary = "게시글 단건 조회")
    @GetMapping("/{id}")
    public ApiResponse<PostResponse> get(@PathVariable Long id) {
        return ApiResponse.ok(postService.findById(id));
    }

    // TODO [8차시]: PUT /api/posts/{id}  게시글 수정 → 200 + ApiResponse<PostResponse>
    //   요청 DTO 는 post/dto/PostUpdateRequest 를 사용 (@Valid 잊지 말기)

    // TODO [8차시]: DELETE /api/posts/{id}  게시글 삭제 → 204
}
