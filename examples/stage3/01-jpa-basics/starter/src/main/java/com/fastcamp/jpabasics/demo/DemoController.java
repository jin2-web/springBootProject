package com.fastcamp.jpabasics.demo;

import java.util.Map;
import java.util.NoSuchElementException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * [3단계 3차시] 영속성 컨텍스트 시연용 API. 호출하고 콘솔의 SQL 로그를 함께 본다.
 *   POST  /demo/members?email=kim@fastcamp.com&nickname=김스프링
 *   GET   /demo/members/1
 *   GET   /demo/members/1/cache                      1차 캐시·동일성
 *   PATCH /demo/members/1/nickname?value=스프링고수     변경 감지 (UPDATE 발생)
 *   PATCH /demo/members/1/nickname-no-tx?value=실패     트랜잭션 없음 (UPDATE 없음)
 */
@RestController
@RequestMapping("/demo/members")
@RequiredArgsConstructor
public class DemoController {

    private final PersistenceContextDemo demo;

    @PostMapping
    public Map<String, Object> create(@RequestParam String email, @RequestParam String nickname) {
        return Map.of("id", demo.createMember(email, nickname));
    }

    @GetMapping("/{id}")
    public Map<String, Object> get(@PathVariable Long id) {
        return demo.findMember(id);
    }

    @GetMapping("/{id}/cache")
    public Map<String, Object> cache(@PathVariable Long id) {
        return demo.firstLevelCache(id);
    }

    @PatchMapping("/{id}/nickname")
    public Map<String, Object> changeNickname(@PathVariable Long id, @RequestParam String value) {
        return Map.of("returned", demo.changeNickname(id, value), "inDb", demo.findMember(id).get("nickname"));
    }

    @PatchMapping("/{id}/nickname-no-tx")
    public Map<String, Object> changeNicknameNoTx(@PathVariable Long id, @RequestParam String value) {
        // returned 는 바뀐 값이지만 inDb 는 그대로인 것을 확인한다
        return Map.of("returned", demo.changeNicknameWithoutTransaction(id, value),
                "inDb", demo.findMember(id).get("nickname"));
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<Map<String, String>> notFound(NoSuchElementException e) {
        return ResponseEntity.status(404).body(Map.of("error", e.getMessage()));
    }
}
