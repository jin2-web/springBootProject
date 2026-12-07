# sproject1 - 스프링부트 기초 예제

Java 17 · Spring Boot 3.5.7 · Gradle 8.14.3 (Gradle Wrapper)

## 실행

```
.\gradlew.bat bootRun
```
브라우저에서 http://localhost:8080/hello 를 엽니다. 종료하려면 `Ctrl + C`를 누릅니다.

| 하고 싶은 것 | 명령 |
|---|---|
| 테스트 실행 | `.\gradlew.bat test` |
| 빌드 (테스트 포함) | `.\gradlew.bat build` |
| 만든 jar 실행 | `java -jar build\libs\sproject1-0.0.1-SNAPSHOT.jar` |
| 빌드 결과 지우기 | `.\gradlew.bat clean` |

Gradle을 따로 설치하지 않아도 됩니다. `gradlew.bat`(Gradle Wrapper)이 맞는 버전을 자동으로 내려받습니다.

## 학습 순서 (파일의 주석에 단계 번호가 있습니다)

| 단계 | 파일 | 배울 내용 |
|---|---|---|
| 1 | `Sproject1Application.java` | 시작점, `@SpringBootApplication` |
| 2 | `hello/HelloController.java` | `@RestController`, `@GetMapping`, `@RequestParam`, `@PathVariable`, JSON 응답 |
| 3 | `member/Member.java`, `MemberRequest.java` | 데이터 클래스(record), 입력값 검증 |
| 4 | `member/MemberService.java` | `@Service`, 스프링 빈 |
| 5 | `member/MemberController.java` | CRUD REST API, 생성자 주입(DI), `ResponseEntity` 상태 코드 |
| 6 | `common/GlobalExceptionHandler.java` | 전역 예외 처리 |
| 7 | `src/test/.../Sproject1ApplicationTests.java` | MockMvc 테스트 |

빌드 설정은 `build.gradle`에 있습니다 (의존성, 자바 버전).

## 직접 호출해 보기 (브라우저)

- http://localhost:8080/hello
- http://localhost:8080/greet?name=철수
- http://localhost:8080/square/7
- http://localhost:8080/info
- http://localhost:8080/members

## 회원 CRUD 호출 (PowerShell, `curl.exe` 사용)

```powershell
# 등록
curl.exe -X POST http://localhost:8080/members -H "Content-Type: application/json" -d '{\"name\":\"영희\",\"age\":25}'

# 전체 조회 / 단건 조회
curl.exe http://localhost:8080/members
curl.exe http://localhost:8080/members/1

# 수정
curl.exe -X PUT http://localhost:8080/members/1 -H "Content-Type: application/json" -d '{\"name\":\"영희\",\"age\":26}'

# 삭제
curl.exe -X DELETE http://localhost:8080/members/1

# 검증 실패 (400 응답)
curl.exe -X POST http://localhost:8080/members -H "Content-Type: application/json" -d '{\"name\":\"\",\"age\":-1}'
```

회원 데이터는 메모리에만 저장되므로 서버를 다시 시작하면 사라집니다.

## 다음에 해 볼 것

1. `HelloController`에 `/add?a=3&b=5` 처럼 두 수를 더하는 API를 직접 추가해 보기
2. `Member`에 `email` 필드를 추가하고 `@Email` 검증 붙여 보기
3. Spring Data JPA와 H2 데이터베이스를 붙여 메모리 Map 대신 DB에 저장하기
