# 1단계 예제 모음

교수안: [`docs/lesson-plans/stage1.md`](../../docs/lesson-plans/stage1.md)

| 차시 | 예제 | 패키지 | 확인 방법 |
| :--: | :-- | :-- | :-- |
| 1·2 | [`01-hello`](01-hello) | `com.fastcamp.hello` | http://localhost:8080/hello |
| 4 | [`02-di`](02-di) | `com.fastcamp.di` | 콘솔 출력 `☕ … 커피 완성!` |
| 5 | [`03-layered`](03-layered) | `com.fastcamp.layered` | `/members/1/greet`, `/price`, `/visits` |
| 6 | [`04-config`](04-config) | `com.fastcamp.config` | `/info` (dev 8080, prod 8081) |
| 7 | [`05-lombok-logging`](05-lombok-logging) | `com.fastcamp.shop` | `/orders?item=아메리카노&quantity=2` |

각 예제는 `starter/`(학생용, `TODO` 주석)와 `solution/`(완성본)으로 나뉘며, 둘 다 **독립 실행 가능한 Gradle 프로젝트**입니다.

- Spring Boot 4.0.10, Gradle 9 (Groovy DSL), `options.release = 17` → JDK 17·21 어디서든 빌드
- IntelliJ에서는 `starter/build.gradle` 또는 `solution/build.gradle`을 **Open as Project**로 연다.

## 공통 문제 해결
| 증상 | 원인과 해결 |
| :-- | :-- |
| `Port 8080 was already in use` | 이전 서버가 실행 중 → IntelliJ에서 정지(■)하거나 다른 예제를 먼저 종료 |
| URL 접속 시 404 | 컨트롤러가 `…Application` 클래스의 패키지 밖에 있음 / 애너테이션 누락 |
| 터미널 출력의 한글이 깨짐 | Windows 콘솔 인코딩 문제. IntelliJ 실행 창은 정상. 터미널에서는 `chcp 65001` 후 실행 |
| Windows 터미널에서 `curl`로 한글 파라미터 전송 시 400 | 셸이 한글을 UTF-8로 보내지 않음 → 브라우저나 Postman으로 테스트 |
| Lombok 애너테이션이 빨간 줄 | Settings → Build → Compiler → Annotation Processors → **Enable annotation processing**, Lombok 플러그인 확인 |
