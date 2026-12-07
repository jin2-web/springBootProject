# CLAUDE.md

이 파일은 이 저장소에서 작업하는 Claude Code에게 주는 안내입니다.

## 프로젝트 개요

스프링부트 입문자를 위한 학습용 예제입니다. 코드는 단순하게 유지하고, 학습자가 읽을 수 있도록 주석과 설명은 한국어로 씁니다.

- Java 17 (설치된 JDK는 21이지만 `build.gradle`의 `options.release = 17`로 17 기준 컴파일)
- Spring Boot 3.5.7, Gradle 8.14.3 (Wrapper 사용, 시스템에 깔린 Gradle 6.0은 쓰지 말 것)
- 패키지 루트: `com.example.sproject1`

## 명령 (Windows PowerShell)

```
.\gradlew.bat bootRun                  # 서버 실행 (http://localhost:8080)
.\gradlew.bat test                     # 전체 테스트
.\gradlew.bat test --tests "*Sproject1ApplicationTests.hello"   # 테스트 하나만
.\gradlew.bat build                    # 빌드 + 테스트, 결과물은 build/libs
.\gradlew.bat clean
```

## 구조

```
src/main/java/com/example/sproject1/
  Sproject1Application.java      시작점
  hello/HelloController.java     기초 GET 예제 (@RequestParam, @PathVariable, JSON)
  member/                        회원 CRUD: Member(record) → MemberService(@Service, 메모리 Map) → MemberController(@RestController)
  common/GlobalExceptionHandler  @Valid 실패 시 400 + {필드: 메시지}
src/test/java/.../Sproject1ApplicationTests.java   MockMvc 통합 테스트
```

- 데이터는 DB 없이 `MemberService`의 `ConcurrentHashMap`에 저장 (재시작 시 사라짐).
- 요청 DTO(`MemberRequest`)와 응답 도메인(`Member`)을 분리. 검증 애노테이션은 요청 DTO에 붙임.

## 작업 규칙

- 학습용이므로 새 개념은 한 번에 하나씩 추가하고, 각 클래스 상단 주석에 `[N단계]` 형식으로 무엇을 배우는지 적는다.
- 의존성 주입은 생성자 주입만 사용한다 (`@Autowired` 필드 주입은 테스트 코드에서만).
- 자바 17에서 쓸 수 없는 문법/API(예: 자바 21의 record 패턴, `SequencedCollection`)는 쓰지 않는다.
- Lombok 같은 추가 라이브러리는 사용자가 요청할 때만 넣는다.
- 새 API를 추가하면 `Sproject1ApplicationTests`에 테스트를 같이 추가하고 `README.md`의 학습 순서/호출 예시도 갱신한다.
- 코드를 바꾼 뒤에는 `.\gradlew.bat build`로 테스트 통과를 확인한다.
