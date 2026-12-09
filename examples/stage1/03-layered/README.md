# 5차시 — 빈 등록과 계층 구조 (`03-layered`)

## 확인 URL (solution)
| URL | 결과 | 배우는 것 |
| :-- | :-- | :-- |
| http://localhost:8080/members/1/greet | `홍길동님, 좋은 오후입니다!` | Controller → Service → Repository, `@Bean`으로 등록한 `Clock` 주입 |
| http://localhost:8080/price | `[정액 할인] 19,000원 / [정률 10% 할인] 18,000원` | 같은 타입 빈 2개: `@Primary`, `@Qualifier` |
| http://localhost:8080/visits | `누적 방문 수: N` | ⚠️ 싱글톤 빈에 상태를 두면 모든 사용자가 공유 |

- 시작 시 콘솔: `[MemberRepository] 초기 데이터 준비 완료` (`@PostConstruct`)
- 정지(■) 시 콘솔: `[MemberRepository] 종료: 자원 정리` (`@PreDestroy`)

## 실습 (starter)
처음 실행하면 앱은 뜨지만 `/members/1/greet`가 **404**입니다. 애너테이션이 빠져 있기 때문입니다.

| TODO | 내용 |
| :-- | :-- |
| 1~3 | `MemberRepository`, `MemberService`, `MemberController`에 알맞은 애너테이션 |
| 4 | `@PreDestroy` 종료 메서드 추가 |
| 5 (도전) | `AppConfig`에 `Clock` 빈 등록 → 시간대별 인사말 |
| 6 | `RateDiscountPolicy`에 `@Component` → 에러 확인 → `@Primary` + `@Qualifier`로 해결 |
