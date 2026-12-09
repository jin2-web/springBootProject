# 7차시 — Lombok, 로깅, 1단계 종합 (`05-lombok-logging`)

카페 주문 API로 1단계 내용(계층 구조, 생성자 주입, 설정, 프로필)을 종합합니다.

## 확인 (solution)
- http://localhost:8080/orders?item=아메리카노&quantity=2 → `[패스트 카페] 아메리카노 2잔 주문 완료 (오늘 총 1건)`
- http://localhost:8080/orders → `상품명을 입력해 주세요.` (WARN 로그)

| 프로필 | 콘솔에 보이는 로그 |
| :-- | :-- |
| `dev` | DEBUG(요청 상세, 저장 내용) + INFO(주문 완료) + WARN |
| `prod` (포트 8081) | INFO + WARN만 — `log.debug()`는 출력되지 않음 |

## Lombok 사용 기준
- 사용: `@Getter`, `@Builder`, `@ToString`, `@RequiredArgsConstructor`, `@Slf4j`
- 사용 안 함: `@Setter`, `@Data` (값이 아무 데서나 바뀔 수 있음, 3단계에서 엔티티와 함께 설명)
- IntelliJ: **Enable annotation processing** 필수

## 실습 (starter) — 1단계 종합 과제
starter는 Lombok 없이 직접 쓴 생성자·getter와 `System.out.println`으로 동작합니다.

| TODO | 내용 |
| :-- | :-- |
| 1 | `Order`를 `@Getter` `@Builder` `@ToString`으로 바꾸고 `Order.builder()` 사용 |
| 2 | 서비스·컨트롤러 생성자를 `@RequiredArgsConstructor`로 |
| 3 | `@Slf4j` + 레벨별 로그(DEBUG/INFO/WARN), `{}` 플레이스홀더 |
| 4 | dev는 `com.fastcamp: debug`, prod는 `info` |
| 5 | `AppProperties`를 주입받아 응답에 가게 이름 추가 |

완성 후 GitHub에 `stage1` 브랜치로 push하고 PR을 만듭니다.
