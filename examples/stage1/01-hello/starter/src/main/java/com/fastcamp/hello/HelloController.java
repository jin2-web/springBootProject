package com.fastcamp.hello;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 1차시 실습: 브라우저 요청에 문자열로 응답하는 컨트롤러.
 * HelloApplication 과 같은 패키지(또는 하위 패키지)에 있어야 스프링이 찾을 수 있다.
 */
@RestController // 이 클래스가 웹 요청을 받는다는 표시 (2단계에서 자세히)
public class HelloController {

    // http://localhost:8080/hello
    @GetMapping("/hello") // GET /hello 요청이 오면 이 메서드를 실행
    public String hello() {
        return "안녕하세요, 스프링 부트!";
    }

    // TODO 1: GET /bye 요청이 오면 작별 인사 문자열을 반환하는 메서드를 만드세요.
    //   - 힌트: 위의 hello() 메서드를 참고해 @GetMapping 경로만 바꾸면 됩니다.
    //   - 완성 후 서버를 재시작하고 http://localhost:8080/bye 에 접속해 확인하세요.

}
