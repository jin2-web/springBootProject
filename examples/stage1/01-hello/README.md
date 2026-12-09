# 1단계 1차시 — 첫 스프링 부트 실행 (`01-hello`)

교수안: [`docs/lesson-plans/stage1.md`](../../../docs/lesson-plans/stage1.md) 1·2차시

| 폴더 | 용도 |
| :-- | :-- |
| `starter/` | 학생용. `HelloController`의 `TODO`를 채운다. |
| `solution/` | 완성본. 강사 시연용. |

- Spring Boot 4.0.10, Gradle(Groovy), 자바 17로 컴파일 (JDK 17·21 모두 가능)
- 패키지: `com.fastcamp.hello`

## 실행 방법
1. IntelliJ에서 `starter/build.gradle`(또는 `solution/build.gradle`)을 **Open as Project**
2. `HelloApplication`의 ▶ 버튼으로 실행 → 콘솔에 `Tomcat started on port 8080` 확인
3. 브라우저에서 접속
   - http://localhost:8080/hello
   - http://localhost:8080/bye (starter는 TODO 완성 후)

터미널에서 실행하려면:
```bash
./gradlew bootRun          # Windows: gradlew.bat bootRun
./gradlew build            # build/libs/hello-0.0.1-SNAPSHOT.jar 생성
java -jar build/libs/hello-0.0.1-SNAPSHOT.jar
```

## 실습 과제
1. `TODO 1`: `GET /bye`에서 작별 인사를 반환하는 메서드 추가
2. `application.yml`의 주석을 풀어 포트를 `9090`으로 바꾸고 http://localhost:9090/hello 로 접속

## 자주 나는 문제
| 증상 | 원인과 해결 |
| :-- | :-- |
| `Port 8080 was already in use` | 이전에 실행한 서버가 켜져 있음 → IntelliJ에서 정지(■)하거나 포트를 변경 |
| `/hello` 접속 시 404 | 컨트롤러가 `com.fastcamp.hello` 패키지 밖에 있음 → 패키지 위치 확인 |
| 한글이 깨짐 | IntelliJ Settings → Editor → File Encodings를 모두 UTF-8로 |
