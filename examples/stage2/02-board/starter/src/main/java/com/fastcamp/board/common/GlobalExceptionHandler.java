package com.fastcamp.board.common;

import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * [2단계 7차시] 컨트롤러에서 던져진 예외를 한곳에서 공통 실패 응답으로 바꾼다.
 * ⚠️ 시큐리티 '필터'에서 나는 예외는 여기까지 오지 않는다 (4단계).
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    // 1) 비즈니스 예외: ErrorCode 에 정한 상태 코드·메시지
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiResponse<Void>> handleBusiness(BusinessException e) {
        ErrorCode code = e.getErrorCode();
        log.info("비즈니스 예외: {}", code);
        return ResponseEntity.status(code.getStatus()).body(ApiResponse.fail(code));
    }

    // 2) @Valid 검증 실패: 400 + 어떤 필드가 왜 틀렸는지
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> handleValidation(MethodArgumentNotValidException e) {
        List<ApiResponse.FieldErrorBody> fieldErrors = e.getBindingResult().getFieldErrors().stream()
                .map(fe -> new ApiResponse.FieldErrorBody(fe.getField(), fe.getDefaultMessage()))
                .toList();
        ErrorCode code = ErrorCode.INVALID_INPUT;
        return ResponseEntity.status(code.getStatus())
                .body(ApiResponse.fail(code, code.getMessage(), fieldErrors));
    }

    // TODO [7차시]: JSON 문법 오류(HttpMessageNotReadableException)를 처리하세요.
    //   지금은 아래 6) Exception 핸들러가 잡아서 500 이 나갑니다. Postman 으로 {"email": 처럼
    //   잘못된 JSON 을 보내 확인한 뒤, 400 + ErrorCode.INVALID_JSON 으로 응답하게 만드세요.

    // 4) 경로 변수·쿼리 파라미터 타입 오류: /api/members/abc
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiResponse<Void>> handleTypeMismatch(MethodArgumentTypeMismatchException e) {
        ErrorCode code = ErrorCode.INVALID_INPUT;
        List<ApiResponse.FieldErrorBody> fieldErrors =
                List.of(new ApiResponse.FieldErrorBody(e.getName(), "형식이 올바르지 않습니다."));
        return ResponseEntity.badRequest().body(ApiResponse.fail(code, code.getMessage(), fieldErrors));
    }

    // 5) 없는 URL, 지원하지 않는 메서드
    //    아래 Exception 핸들러가 이것까지 잡아 500 으로 만들지 않도록 따로 처리한다.
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleNoResource(NoResourceFoundException e) {
        return ResponseEntity.status(ErrorCode.RESOURCE_NOT_FOUND.getStatus())
                .body(ApiResponse.fail(ErrorCode.RESOURCE_NOT_FOUND));
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiResponse<Void>> handleMethodNotSupported(HttpRequestMethodNotSupportedException e) {
        return ResponseEntity.status(ErrorCode.METHOD_NOT_ALLOWED.getStatus())
                .body(ApiResponse.fail(ErrorCode.METHOD_NOT_ALLOWED));
    }

    // 6) 그 밖의 모든 예외: 원인은 로그에만 남기고 응답에는 숨긴다
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleUnexpected(Exception e) {
        log.error("예상하지 못한 오류", e);
        return ResponseEntity.internalServerError().body(ApiResponse.fail(ErrorCode.INTERNAL_ERROR));
    }
}
