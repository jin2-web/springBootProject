# 스프링 부트 60시간 수업 — 교수안과 예제

자바 기초 문법을 익힌 학습자가 **실무형 REST API 백엔드를 설계·구현·테스트하고 Docker로 배포**하기까지의 60시간 과정입니다.
1일 8시간 기준 약 7.5일, 주 3회 3시간 기준 20회차 분량입니다.

- **교육 목표:** Spring Boot의 핵심 원리(IoC/DI)를 이해하고, Spring Data JPA와 Spring Security(JWT)를 활용해 DB 연동과 인증/인가가 포함된 RESTful API 서버를 독자적으로 설계·구현·테스트하고 Docker로 배포할 수 있다.
- **선수 지식:** Java 기본 문법(객체지향, 컬렉션, 람다/스트림), 기초 SQL과 RDBMS 개념
- **개발 환경:** JDK 17, IntelliJ IDEA, Spring Boot 4.0.x, Gradle(Groovy), MySQL(메인) / PostgreSQL(비교 실습), Docker, Postman, Swagger UI, Git/GitHub

---

## 단계별 교수안

| 단계 | 시간 | 모듈 | 주요 학습 내용 | 실습·산출물 | 교수안·예제 |
| :--: | :--: | :-- | :-- | :-- | :-- |
| 1 | 7 | 스프링 부트 입문과 핵심 원리 | 프로젝트 구조, Gradle, `application.yml`·프로필·환경변수, IoC/DI(생성자 주입), Bean 스코프·생명주기, Lombok, SLF4J 로깅, Git/GitHub | 개발 환경 세팅, 계층별 빈 등록과 의존성 주입 | ✅ [교수안](docs/lesson-plans/stage1.md) · [예제](examples/stage1) |
| 2 | 9 | Spring Web MVC와 REST API 설계 | HTTP·REST 원칙, `@RestController`, 요청 매핑, 파라미터 바인딩, DTO, Bean Validation, `@RestControllerAdvice`·공통 응답 포맷, Swagger 기초, `@WebMvcTest` 맛보기 | 인메모리 회원/게시글 CRUD API, Postman·Swagger 테스트 | ✅ [교수안](docs/lesson-plans/stage2.md) · [예제](examples/stage2) |
| 3 | 15 | Spring Data JPA와 DB 연동 | 영속성 컨텍스트, **트랜잭션**(`@Transactional`, `readOnly`), 엔티티 매핑·Auditing, 연관관계, 지연 로딩·OSIV, N+1 해결, 쿼리 메서드·`@Query`·페이징, Docker Compose로 DB 실행 | MySQL 연동과 ERD 설계, PostgreSQL 비교, 게시판·댓글·좋아요 영속성 계층. **사전 과제:** 미니 프로젝트 주제·ERD | ✅ [교수안](docs/lesson-plans/stage3.md) · [예제](examples/stage3) |
| 4 | 11 | 스프링 시큐리티와 JWT | 인증·인가, 필터 체인, `SecurityFilterChain`(람다 DSL), `PasswordEncoder`, JWT 발급·검증 필터, USER/ADMIN 권한, 필터 예외 처리(401/403), CORS, Refresh Token 개념 | 회원가입·로그인 API, Access Token 기반 보안 적용 | 작성 예정 |
| 5 | 6 | 테스트와 API 문서화 | JUnit 5·Mockito 단위 테스트, `@WebMvcTest`·`@DataJpaTest`(`@MockitoBean`), `@WithMockUser`, Swagger JWT 인증 설정 | Service 단위 테스트, 인증 API 테스트와 문서 완성 | 작성 예정 |
| 6 | 12 | 실전 미니 프로젝트와 배포 | 요구사항·API 명세, 핵심 기능 구현, React 템플릿 연동, **Docker·Docker Compose 배포(필수)**, AWS EC2(선택), 코드 리뷰·발표 | 백엔드 API 서버 완성본(GitHub, Dockerfile 포함), 시연과 회고 | 작성 예정 |

> 2단계에서 만든 게시판 프로젝트(`com.fastcamp.board`)를 3단계 JPA, 4단계 시큐리티, 5단계 테스트로 계속 확장합니다.

### 1단계 차시 (7시간)
| 차시 | 주제 | 예제 |
| :--: | :-- | :-- |
| 1·2 | 프레임워크 개념과 첫 실행, 프로젝트 구조와 Gradle | `examples/stage1/01-hello` |
| 3 | Git/GitHub 기초 | 학생 개인 저장소 |
| 4 | IoC와 DI | `examples/stage1/02-di` |
| 5 | 빈 등록과 계층 구조, 스코프·생명주기 | `examples/stage1/03-layered` |
| 6 | 설정과 프로필, 환경변수 | `examples/stage1/04-config` |
| 7 | Lombok, 로깅, 1단계 종합 | `examples/stage1/05-lombok-logging` |

### 2단계 차시 (9시간)
| 차시 | 주제 | 예제 |
| :--: | :-- | :-- |
| 1~3 | HTTP·REST 원칙, `@RestController`와 요청 매핑, 파라미터 바인딩 | `examples/stage2/01-mapping` |
| 4~5 | 회원 CRUD API(인메모리), DTO 패턴 | `examples/stage2/02-board` |
| 6~7 | Bean Validation, 전역 예외 처리와 공통 응답 포맷 | `examples/stage2/02-board` |
| 8~9 | 게시글 CRUD와 Swagger UI, `@WebMvcTest` | `examples/stage2/02-board` |

### 3단계 차시 (15시간)

| 차시 | 주제 | 예제 |
| :--: | :-- | :-- |
| 1~2 | ORM·JPA 개념, Docker Compose로 MySQL 실행, 엔티티 매핑 | `examples/stage3/01-jpa-basics` |
| 3~4 | 영속성 컨텍스트(1차 캐시·변경 감지), 트랜잭션(롤백·전파·내부 호출 함정) | `examples/stage3/01-jpa-basics` |
| 5~7 | 게시판 JPA 전환, 쿼리 메서드·`@Query`, Auditing | `examples/stage3/02-board-jpa` |
| 8~10 | `@ManyToOne`, 양방향·cascade(댓글), 중간 엔티티·유니크 제약(좋아요) | `examples/stage3/02-board-jpa` |
| 11~13 | 지연 로딩·OSIV, N+1 해결(fetch join·`@EntityGraph`·batch size), 페이징·정렬 | `examples/stage3/02-board-jpa` |
| 14~15 | PostgreSQL 전환, `@DataJpaTest`, 단계 정리와 미니 프로젝트 사전 과제 | `examples/stage3/02-board-jpa` |

---

## 저장소 구조

```
├─ CLAUDE.md                     수업 계획안과 교수안·예제 작업 규칙
├─ docs/lesson-plans/            단계별 교수안 (stage1.md ~ stage3.md ...)
├─ examples/
│  ├─ stage1/NN-주제/starter     학생용 (TODO 주석으로 빈칸 표시, 그대로 빌드·실행 가능)
│  │               /solution    완성본 (강사 시연용)
│  ├─ stage2/...
│  └─ stage3/...                3단계부터 실행에 Docker Desktop 필요 (테스트는 H2)
└─ src/, build.gradle            기초 예제 프로젝트 (아래 '기초 예제' 참고)
```

- 교수안은 차시(1시간)마다 **학습 목표 → 설명 포인트 → 시연 코드 → 실습 과제 → 확인 질문 → 💡 심화** 순서로 구성됩니다.
- 예제의 `starter`와 `solution`은 각각 독립 실행되는 Gradle 프로젝트입니다. (Spring Boot 4.0.10, `options.release = 17`로 JDK 17·21 모두 빌드 가능)

## 예제 실행

IntelliJ에서 원하는 예제의 `starter/build.gradle` 또는 `solution/build.gradle`을 **Open as Project**로 열고 `…Application`을 실행합니다.

터미널에서는:
```powershell
cd examples\stage2\02-board\solution
.\gradlew.bat bootRun        # 서버 실행
.\gradlew.bat test           # 테스트
```
예제별 URL과 실습 과제는 각 폴더의 `README.md`에 있습니다. 공통 문제 해결은 [1단계 README](examples/stage1/README.md#공통-문제-해결)를 참고하세요.

---

## 기초 예제 (루트 프로젝트)

저장소 루트의 `src/`는 수업 계획안 이전에 만든 스프링부트 기초 예제입니다. (Java 17 · Spring Boot 3.5.7 · Gradle 8.14.3, 패키지 `com.example.sproject1`)

```powershell
.\gradlew.bat bootRun        # http://localhost:8080/hello
.\gradlew.bat test
```

| 순서 | 파일 | 배울 내용 |
|---|---|---|
| 1 | `Sproject1Application.java` | 시작점, `@SpringBootApplication` |
| 2 | `hello/HelloController.java` | `@RestController`, `@GetMapping`, `@RequestParam`, `@PathVariable`, JSON 응답 |
| 3 | `member/Member.java`, `MemberRequest.java` | 데이터 클래스(record), 입력값 검증 |
| 4 | `member/MemberService.java` | `@Service`, 스프링 빈 |
| 5 | `member/MemberController.java` | CRUD REST API, 생성자 주입(DI), `ResponseEntity` 상태 코드 |
| 6 | `common/GlobalExceptionHandler.java` | 전역 예외 처리 |
| 7 | `src/test/.../Sproject1ApplicationTests.java` | MockMvc 테스트 |

호출 예시: http://localhost:8080/hello · http://localhost:8080/greet?name=철수 · http://localhost:8080/square/7 · http://localhost:8080/members

```powershell
# 회원 등록 / 조회 (PowerShell, curl.exe)
curl.exe -X POST http://localhost:8080/members -H "Content-Type: application/json" -d '{\"name\":\"영희\",\"age\":25}'
curl.exe http://localhost:8080/members
```
