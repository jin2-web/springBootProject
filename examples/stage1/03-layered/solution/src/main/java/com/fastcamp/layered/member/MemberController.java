package com.fastcamp.layered.member;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** 홀 직원: 요청을 받아 Service 에 전달하고 결과를 돌려준다. */
@RestController
public class MemberController {

    private final MemberService memberService;

    public MemberController(MemberService memberService) {
        this.memberService = memberService;
    }

    // http://localhost:8080/members/1/greet
    @GetMapping("/members/1/greet")
    public String greet() {
        return memberService.greet(1L);
    }
}
