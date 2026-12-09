# 4차시 — IoC와 DI (`02-di`)

웹 서버 없이 콘솔로 결과를 확인하는 예제입니다. `DiApplication`을 실행하면 `☕ 아라비카 커피 완성!`이 출력됩니다.

## 시연 순서 (solution)
1. **스프링 없이** `nospring/PlainJavaMain` 실행
   - `HardCodedCoffeeMachine`: 원두를 직접 `new` → 교체 불가
   - `InjectedCoffeeMachine`: 생성자로 원두를 주입 → 머신 코드 그대로 원두 교체
2. **스프링에게 조립 맡기기** `DiApplication` 실행 → `coffee` 패키지의 `@Component` 빈이 자동 조립
3. `ArabicaBean`의 `@Component` 주석을 풀어 두 원두를 모두 빈으로 만들면 → `NoUniqueBeanDefinitionException` (5차시 예고)
4. `CoffeeMachineTest` 실행 → 생성자 주입은 가짜 원두로 쉽게 테스트, 필드 주입은 `new`로 만들면 NPE

## 실습 (starter)
| TODO | 내용 |
| :-- | :-- |
| 1 | `CoffeeMachine`의 필드 주입을 생성자 주입으로 변경 |
| 2 | `RobustaBean` 완성 후 `@Component`를 옮겨 **CoffeeMachine 수정 없이** 원두 교체 |

완성 기준: 실행 시 `☕ 로부스타 커피 완성!`
