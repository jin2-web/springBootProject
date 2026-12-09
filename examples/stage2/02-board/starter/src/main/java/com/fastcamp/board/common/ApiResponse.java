package com.fastcamp.board.common;

import java.util.List;

/**
 * [2단계 7차시] 모든 API 의 공통 응답 포맷.
 * 성공: {"success":true,  "data":{...}, "error":null}
 * 실패: {"success":false, "data":null,  "error":{"code":"...","message":"...","fieldErrors":[...]}}
 */
public record ApiResponse<T>(boolean success, T data, ErrorBody error) {

    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(true, data, null);
    }

    public static ApiResponse<Void> fail(ErrorCode code) {
        return fail(code, code.getMessage(), List.of());
    }

    public static ApiResponse<Void> fail(ErrorCode code, String message, List<FieldErrorBody> fieldErrors) {
        return new ApiResponse<>(false, null, new ErrorBody(code.name(), message, fieldErrors));
    }

    public record ErrorBody(String code, String message, List<FieldErrorBody> fieldErrors) {
    }

    public record FieldErrorBody(String field, String message) {
    }
}
