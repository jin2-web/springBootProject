package com.fastcamp.layered.member;

import org.springframework.web.bind.annotation.GetMapping;

// TODO 3: 웹 요청을 받는 컨트롤러 빈이 되도록 애너테이션을 붙이세요.
//   완성 후 http://localhost:8080/members/1/greet 접속 → "홍길동님, 환영합니다!"
public class MemberController {

    private final MemberService memberService;

    public MemberController(MemberService memberService) {
        this.memberService = memberService;
    }

    @GetMapping("/members/1/greet")
    public String greet() {
        return memberService.greet(1L);
    }
}
