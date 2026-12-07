package com.example.sproject1.hello;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * [2단계] 가장 기본적인 컨트롤러
 *
 * @RestController : 메서드가 반환하는 값을 그대로 HTTP 응답 본문으로 보냄
 *                   (문자열은 그대로, 객체는 JSON으로 변환)
 */
@RestController
public class HelloController {

    // GET http://localhost:8080/hello
    @GetMapping("/hello")
    public String hello() {
        return "안녕하세요, 스프링부트!";
    }

    // 쿼리 파라미터 받기
    // GET http://localhost:8080/greet?name=철수
    @GetMapping("/greet")
    public String greet(@RequestParam(defaultValue = "손님") String name) {
        return name + "님, 반갑습니다!";
    }

    // 경로 변수 받기
    // GET http://localhost:8080/square/7
    @GetMapping("/square/{number}")
    public int square(@PathVariable int number) {
        return number * number;
    }

    // 객체(Map)를 반환하면 자동으로 JSON이 됨
    // GET http://localhost:8080/info
    @GetMapping("/info")
    public Map<String, Object> info() {
        return Map.of(
                "app", "sproject1",
                "version", "0.0.1",
                "javaVersion", System.getProperty("java.version")
        );
    }
}
