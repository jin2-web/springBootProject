package com.fastcamp.board.post;

import com.fastcamp.board.common.ApiResponse;
import com.fastcamp.board.common.PageResponse;
import com.fastcamp.board.post.dto.PostCreateRequest;
import com.fastcamp.board.post.dto.PostResponse;
import com.fastcamp.board.post.dto.PostSummaryResponse;
import com.fastcamp.board.post.dto.PostUpdateRequest;
import io.swagger.v3.oas.annotations.Operation;
import org.springdoc.core.annotations.ParameterObject;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** 게시글 API */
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

    @Operation(summary = "게시글 목록·검색 (페이징)",
               description = "예: ?page=0&size=10&sort=createdAt,desc&keyword=스프링  (authorId 가 있으면 keyword 보다 우선)")
    @GetMapping
    public ApiResponse<PageResponse<PostSummaryResponse>> list(
            @RequestParam(required = false) Long authorId,
            @RequestParam(required = false) String keyword,
            @ParameterObject // Swagger 에 page, size, sort 입력칸 표시
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return ApiResponse.ok(postService.search(authorId, keyword, pageable));
    }

    @Operation(summary = "게시글 단건 조회")
    @GetMapping("/{id}")
    public ApiResponse<PostResponse> get(@PathVariable Long id) {
        // TODO [11차시]: 호출하면 500 이 난다. 콘솔에서 LazyInitializationException 을 찾아 원인을 설명해 보고
        //               return ApiResponse.ok(postService.findById(id)); 로 고치세요.
        //   (8차시 TODO 에서 LAZY 로 바꾼 뒤에 재현된다. OSIV 가 꺼져 있어 트랜잭션이 끝나면 지연 로딩 불가)
        Post post = postService.findEntityById(id);       // 트랜잭션은 여기서 끝났다
        return ApiResponse.ok(PostResponse.of(post, 0, 0)); // post.getMember().getNickname() → 지연 로딩 시도
    }

    @Operation(summary = "게시글 수정")
    @PutMapping("/{id}")
    public ApiResponse<PostResponse> update(@PathVariable Long id,
                                            @Valid @RequestBody PostUpdateRequest request) {
        return ApiResponse.ok(postService.update(id, request));
    }

    @Operation(summary = "게시글 삭제", description = "댓글은 cascade 로, 좋아요는 먼저 일괄 삭제된다.")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        postService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
