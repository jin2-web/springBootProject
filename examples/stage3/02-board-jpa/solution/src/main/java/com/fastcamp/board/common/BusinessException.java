package com.fastcamp.board.common;

import lombok.Getter;

/** [2단계 7차시] 비즈니스 규칙 위반을 나타내는 예외. ErrorCode 하나를 담는다. */
@Getter
public class BusinessException extends RuntimeException {

    private final ErrorCode errorCode;

    public BusinessException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.errorCode = errorCode;
    }
}
