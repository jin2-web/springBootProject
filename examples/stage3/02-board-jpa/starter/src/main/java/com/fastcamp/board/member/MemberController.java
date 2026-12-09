package com.fastcamp.board.member;

import com.fastcamp.board.common.ApiResponse;
import com.fastcamp.board.member.dto.MemberJoinRequest;
import com.fastcamp.board.member.dto.MemberResponse;
import com.fastcamp.board.member.dto.MemberUpdateRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** [2단계 4~8차시] 회원 API. 예외 처리는 GlobalExceptionHandler 가 맡으므로 성공 흐름만 쓴다. */
@Tag(name = "회원", description = "회원 CRUD API")
@RestController
@RequestMapping("/api/members")
@RequiredArgsConstructor
public class MemberController {

    private final MemberService memberService;

    @Operation(summary = "회원 가입")
    @PostMapping
    public ResponseEntity<ApiResponse<MemberResponse>> join(@Valid @RequestBody MemberJoinRequest request) {
        MemberResponse response = memberService.join(request);
        return ResponseEntity.created(URI.create("/api/members/" + response.id()))
                .body(ApiResponse.ok(response));
    }

    @Operation(summary = "회원 목록")
    @GetMapping
    public ApiResponse<List<MemberResponse>> list() {
        return ApiResponse.ok(memberService.findAll());
    }

    @Operation(summary = "회원 단건 조회")
    @GetMapping("/{id}")
    public ApiResponse<MemberResponse> get(@PathVariable Long id) {
        return ApiResponse.ok(memberService.findById(id));
    }

    @Operation(summary = "회원 정보 수정", description = "닉네임만 수정할 수 있다.")
    @PutMapping("/{id}")
    public ApiResponse<MemberResponse> update(@PathVariable Long id,
                                              @Valid @RequestBody MemberUpdateRequest request) {
        return ApiResponse.ok(memberService.update(id, request));
    }

    @Operation(summary = "회원 탈퇴")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        memberService.delete(id);
        return ResponseEntity.noContent().build(); // 204: 바디 없음
    }
}
