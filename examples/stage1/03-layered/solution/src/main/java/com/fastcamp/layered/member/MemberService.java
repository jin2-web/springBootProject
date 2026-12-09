package com.fastcamp.layered.member;

import java.time.Clock;
import java.time.LocalTime;
import org.springframework.stereotype.Service;

/** 주방장: 비즈니스 로직 담당. Repository 와 Clock 을 생성자로 주입받는다. */
@Service
public class MemberService {

    private final MemberRepository memberRepository;
    private final Clock clock; // 외부 클래스(java.time.Clock) → AppConfig 에서 @Bean 으로 등록

    public MemberService(MemberRepository memberRepository, Clock clock) {
        this.memberRepository = memberRepository;
        this.clock = clock;
    }

    public String greet(Long id) {
        int hour = LocalTime.now(clock).getHour();
        String timeGreeting = hour < 12 ? "좋은 아침입니다" : "좋은 오후입니다";
        return memberRepository.findName(id) + "님, " + timeGreeting + "!";
    }
}
