package com.fastcamp.board.common;

import java.util.List;
import org.springframework.data.domain.Page;

/** [3단계 13차시] Page 를 그대로 내보내지 않고 필요한 정보만 담는다 */
public record PageResponse<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean hasNext) {

    public static <T> PageResponse<T> from(Page<T> page) {
        return new PageResponse<>(page.getContent(), page.getNumber(), page.getSize(),
                page.getTotalElements(), page.getTotalPages(), page.hasNext());
    }
}
