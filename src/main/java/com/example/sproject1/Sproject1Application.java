package com.example.sproject1;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * [1단계] 애플리케이션 시작점
 *
 * @SpringBootApplication 하나에 세 가지 기능이 들어 있습니다.
 *  - @Configuration       : 이 클래스가 설정 클래스임
 *  - @EnableAutoConfiguration : 의존성을 보고 필요한 설정을 자동으로 해줌 (예: 내장 톰캣)
 *  - @ComponentScan       : 이 패키지(com.example.sproject1) 아래의 @Controller, @Service 등을 찾아 빈으로 등록
 */
@SpringBootApplication
public class Sproject1Application {

    public static void main(String[] args) {
        SpringApplication.run(Sproject1Application.class, args);
    }
}
