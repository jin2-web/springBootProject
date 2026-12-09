package com.fastcamp.board.member;

import com.fastcamp.board.member.dto.MemberJoinRequest;
import com.fastcamp.board.member.dto.MemberResponse;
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
import org.springframework.web.bind.annotation.RestController;

/**
 * [2단계 4~8차시] 회원 API. 예외 처리는 GlobalExceptionHandler 가 맡으므로 성공 흐름만 쓴다.
 *
 * TODO [7차시]: 모든 성공 응답을 ApiResponse.ok(...) 로 감싸세요.
 *   예) ResponseEntity<ApiResponse<MemberResponse>>, ApiResponse<List<MemberResponse>>
 *   게시글 API(PostController)가 완성된 모습이니 참고하세요.
 * TODO [8차시]: 클래스에 @Tag(name = "회원"), 각 메서드에 @Operation(summary = "...") 를 붙이세요.
 */
@RestController
@RequestMapping("/api/members")
@RequiredArgsConstructor
public class MemberController {

    private final MemberService memberService;

    // POST /api/members  → 201 + Location 헤더
    @PostMapping
    public ResponseEntity<MemberResponse> join(@Valid @RequestBody MemberJoinRequest request) {
        MemberResponse response = memberService.join(request);
        return ResponseEntity.created(URI.create("/api/members/" + response.id()))
                .body(response);
    }

    // GET /api/members  (⚠️ 지금은 password 가 노출된다 → 5차시 TODO)
    @GetMapping
    public List<Member> list() {
        return memberService.findAll();
    }

    // GET /api/members/{id}
    @GetMapping("/{id}")
    public MemberResponse get(@PathVariable Long id) {
        return memberService.findById(id);
    }

    // TODO [4·5·6차시]: PUT /api/members/{id}  닉네임 수정 → 200
    //   @Valid @RequestBody MemberUpdateRequest 를 받는다

    // TODO [4차시]: DELETE /api/members/{id}  회원 탈퇴 → 204 (ResponseEntity.noContent().build())
}
