package com.fastcamp.layered.member;

// TODO 2: 이 클래스가 '서비스 계층' 빈으로 등록되도록 애너테이션을 붙이세요.
public class MemberService {

    private final MemberRepository memberRepository;

    public MemberService(MemberRepository memberRepository) {
        this.memberRepository = memberRepository;
    }

    public String greet(Long id) {
        return memberRepository.findName(id) + "님, 환영합니다!";
    }

    // TODO 5 (도전): 시간대별 인사말 만들기
    //   1) config/AppConfig 에 java.time.Clock 빈을 @Bean 으로 등록
    //   2) 생성자로 Clock 을 함께 주입받아, 12시 전이면 "좋은 아침입니다", 아니면 "좋은 오후입니다"
    //      힌트: LocalTime.now(clock).getHour()
}
