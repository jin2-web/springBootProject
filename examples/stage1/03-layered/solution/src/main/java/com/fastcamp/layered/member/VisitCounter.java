package com.fastcamp.layered.member;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * [주의 시연] 싱글톤 빈에 상태(필드)를 두면 모든 사용자가 같은 값을 공유한다.
 * 브라우저 두 개(또는 시크릿 창)로 /visits 를 번갈아 열어 보면 숫자가 이어서 올라간다.
 * → 사용자별 데이터는 빈의 필드에 저장하면 안 된다.
 */
@RestController
public class VisitCounter {

    private int count; // ⚠️ 모든 요청이 공유하는 값

    @GetMapping("/visits")
    public String visit() {
        count++;
        return "누적 방문 수: " + count + " (모든 사용자가 같은 count 를 공유합니다)";
    }
}
