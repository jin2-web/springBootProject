package com.fastcamp.board.common;

import java.util.List;
import org.springframework.data.domain.Slice;

/** [3단계 13차시] 전체 개수 없이 '다음 페이지가 있는지'만 알려 준다 (무한 스크롤용) */
public record SliceResponse<T>(List<T> content, int page, int size, boolean hasNext) {

    public static <T> SliceResponse<T> from(Slice<T> slice) {
        return new SliceResponse<>(slice.getContent(), slice.getNumber(), slice.getSize(), slice.hasNext());
    }
}
