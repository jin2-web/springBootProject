package com.fastcamp.board.demo;

import com.fastcamp.board.common.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * [3단계 12차시] N+1 비교 API. 응답의 queryCount 와 콘솔 SQL 로그를 함께 본다.
 * 더미 데이터(게시글 30개, 작성자 5명) 기준 예상: naive 6, fetch-join 1, entity-graph 1
 */
@Tag(name = "데모", description = "N+1 문제 비교")
@RestController
@RequestMapping("/api/demo/n-plus-one")
@RequiredArgsConstructor
public class NPlusOneDemoController {

    private final NPlusOneDemoService demoService;

    @Operation(summary = "❌ 지연 로딩 그대로 (N+1)")
    @GetMapping("/naive")
    public ApiResponse<NPlusOneDemoService.DemoResult> naive() {
        return ApiResponse.ok(demoService.naive());
    }

    @Operation(summary = "✅ fetch join")
    @GetMapping("/fetch-join")
    public ApiResponse<NPlusOneDemoService.DemoResult> fetchJoin() {
        return ApiResponse.ok(demoService.fetchJoin());
    }

    @Operation(summary = "✅ @EntityGraph")
    @GetMapping("/entity-graph")
    public ApiResponse<NPlusOneDemoService.DemoResult> entityGraph() {
        return ApiResponse.ok(demoService.entityGraph());
    }
}
