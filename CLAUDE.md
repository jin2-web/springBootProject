# 스프링 부트(Spring Boot) 60시간 수업 계획안

자바(Java) 기초 문법을 익힌 학습자를 대상으로, 실무형 REST API 백엔드 애플리케이션을 구축하고 배포하기까지의 흐름을 담은 **총 60시간(1일 8시간 기준 약 7.5일 또는 주 3회 3시간 기준 20회차) 표준 수업 계획안**입니다.

---

## 1. 과정 개요

- **교육 목표:** Spring Boot의 핵심 원리(IoC/DI)를 이해하고, Spring Data JPA와 Spring Security(JWT)를 활용하여 데이터베이스 연동 및 인증/인가가 포함된 RESTful API 서버를 독자적으로 설계·구현·테스트하고 Docker로 배포할 수 있다.
- **선수 지식:** Java 기본 문법(객체지향, 컬렉션, 람다/스트림), 기초 SQL 및 RDBMS 개념
- **개발 환경:** JDK 17, IntelliJ IDEA, Spring Boot 4.0.x, Gradle(Groovy), MySQL(메인) / PostgreSQL(Docker Compose로 비교 실습), Docker, Postman, Swagger UI, Git/GitHub

---

## 2. 주차/단계별 세부 강의 계획 (총 60시간)

| 단계 (시수)           | 모듈명                                  | 세부 학습 내용                                                                                                                                                                                                                                                                                                                                                  | 실습 및 산출물                                                                                                                                   |
| :-------------------- | :-------------------------------------- | :-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | :----------------------------------------------------------------------------------------------------------------------------------------------- |
| **1단계**<br>(7시간)  | **스프링 부트 입문 및 핵심 원리**       | • 프레임워크 개념 및 Spring Boot 프로젝트 구조 이해<br>• 빌드 도구(Gradle), `application.yml` 설정 및 프로필(`dev`/`prod`) 분리, 환경변수로 비밀값 관리<br>• 핵심 원리: IoC 및 DI(생성자 주입), Bean 스코프·생명주기 개요<br>• Lombok 활용(엔티티에 `@Data`·`@Setter` 지양) 및 로깅(SLF4J/Logback) 설정<br>• Git/GitHub 기초(커밋, 브랜치, PR) — 이후 매 단계 커밋 과제 | • 개발 환경 세팅 및 첫 실행, GitHub 저장소 생성<br>• 계층별 빈(Bean) 등록 및 의존성 주입 구조 실습                                              |
| **2단계**<br>(9시간)  | **Spring Web MVC와 REST API 설계**      | • HTTP 프로토콜 기초 및 RESTful API 설계 원칙<br>• `@RestController`, 요청 매핑(`@GetMapping` 등), 파라미터 바인딩<br>• DTO 패턴 설계 및 Bean Validation을 이용한 입력값 검증<br>• `@RestControllerAdvice` 기반 전역 예외 처리 및 공통 응답 포맷 정의<br>• Springdoc OpenAPI(Swagger UI) 기본 연동<br>• `@WebMvcTest` 맛보기                                         | • 인메모리 기반 회원/게시글 CRUD REST API 구현<br>• Postman·Swagger UI를 활용한 API 테스트<br>• 컨트롤러 슬라이스 테스트 1~2개 작성             |
| **3단계**<br>(15시간) | **Spring Data JPA와 데이터베이스 연동** | • ORM 개념 및 JPA 영속성 컨텍스트(1차 캐시, 변경 감지)<br>• **트랜잭션 관리:** `@Transactional` 범위, `readOnly`, 전파 개요<br>• 엔티티 매핑(`@Entity`, `@Id`, 생성 전략) 및 Auditing(생성/수정일 자동화)<br>• 연관관계 매핑(`@OneToMany`, `@ManyToOne`), 지연 로딩과 프록시, OSIV<br>• N+1 문제 해결 전략(fetch join, `@EntityGraph`, batch size)<br>• `JpaRepository`, 쿼리 메서드, `@Query`, `Pageable` 페이징/정렬<br>• Docker Compose로 DB 실행, `@DataJpaTest` 맛보기 | • MySQL 연동 및 도메인 ERD 설계, PostgreSQL로 전환 비교 실습<br>• 게시판·댓글·좋아요 도메인 영속성 계층 구현<br>• **사전 과제:** 미니 프로젝트 주제·ERD 초안 제출 |
| **4단계**<br>(11시간) | **스프링 시큐리티와 JWT 인증/인가**     | • 인증(Authentication)과 인가(Authorization)의 이해<br>• Spring Security 필터 체인 구조, 람다 DSL 기반 `SecurityFilterChain` 설정, `PasswordEncoder`<br>• 세션 기반 인증과 토큰 기반 인증의 차이점<br>• JWT 발급, 검증 필터 구현 및 권한별(USER/ADMIN) 접근 제어(URL·`@PreAuthorize`)<br>• 필터 예외 처리: `AuthenticationEntryPoint`, `AccessDeniedHandler`로 401/403 공통 응답<br>• CORS 설정<br>• Refresh Token 개념(구현은 선택 과제) | • 회원가입·로그인 API 구현<br>• Access Token 기반 API 보안 적용 및 권한 테스트<br>• 401/403 응답 포맷 통일                                      |
| **5단계**<br>(6시간)  | **테스트 코드 작성 및 API 문서화**      | • 단위 테스트(JUnit 5, Mockito)를 통한 비즈니스 로직 검증<br>• `@WebMvcTest`, `@DataJpaTest` 슬라이스 테스트 정리(`@MockitoBean` 사용)<br>• 시큐리티 테스트(`@WithMockUser`)<br>• Swagger UI 심화: JWT Bearer 인증 설정, 응답 스키마·예시 문서화                                                                                                                    | • 핵심 Service 계층 단위 테스트 코드 작성<br>• 인증이 필요한 API의 테스트 및 Swagger 문서 완성                                                  |
| **6단계**<br>(12시간) | **실전 미니 프로젝트 및 배포**          | • 사전 과제(주제·ERD) 기반 요구사항 확정 및 API 명세 작성<br>• 백엔드 핵심 기능 구현 및 강사 제공 프론트엔드(React) 템플릿 연동<br>• **Docker 컨테이너화 및 Docker Compose 배포(필수)**, AWS EC2 배포(시연·선택 과제)<br>• 코드 리뷰 및 최종 결과물 발표                                                                                                                | • 실전 백엔드 API 서버 완성본 (GitHub 저장소, Dockerfile 포함)<br>• 기능 시연 및 트러블슈팅 회고                                                |

---

## 3. 운영 시 유의사항

- **Spring Boot 4.x 호환성:** 인터넷 자료 대부분이 Boot 3 기준이므로 강의 자료 제작 시 아래 차이를 직접 확인한다.
  - Spring Security 7: `.and()` 체이닝 제거, 람다 DSL만 지원
  - 테스트: `@MockBean` 제거 → `@MockitoBean`, 테스트 starter·패키지 모듈화
  - Jackson 3(패키지 변경), Hibernate 7, Boot 4 호환 springdoc 버전 사용
  - 자료 안정성이 중요하면 Boot 3.5.x 사용도 대안으로 고려
- **테스트 분산:** 테스트를 5단계에만 몰지 않고 2·3단계에서 슬라이스 테스트를 먼저 경험하게 한다.
- **미니 프로젝트 준비:** 주제·ERD는 3단계 종료 시점 사전 과제로 받아 6단계 구현 시간을 확보한다.
- **Git 습관화:** 매 단계 종료 시 GitHub 커밋을 과제로 확인한다.

---

## 4. 교수안·예제 작업 규칙 (Claude 작업 시 준수)

### 기술 기준
- **Spring Boot 4.0.x, JDK 17, Gradle(Groovy DSL)**. Boot 4 기준 API만 사용한다(Security 람다 DSL, `@MockitoBean`, Jackson 3 등). Boot 3과 다른 부분은 교수안에 주의사항으로 적는다.
- 기본 패키지는 **`com.fastcamp.<주제>`** (예: `com.fastcamp.di`, `com.fastcamp.board`). Java 관례에 따라 소문자로 쓴다.
- 강사 PC에는 JDK 21이 설치되어 있으므로, 예제는 `java { toolchain { languageVersion = JavaLanguageVersion.of(17) } }` 대신 **`tasks.withType(JavaCompile) { options.release = 17 }`** 로 17 바이트코드를 생성해 JDK 17·21 어디서든 빌드되게 한다.
- 예제를 만들면 반드시 `gradlew build`(가능하면 실행까지)로 검증하고 결과를 보고한다.

### 학생 수준과 서술 방식
- **혼합 수준:** 본문은 Java 문법만 아는 비전공자 기준으로 비유와 단계별 시연 중심으로 쓴다. 원리·내부 동작·실무 관행은 `> 💡 심화` 박스로 분리한다.
- 코드 주석은 한글로 쓰고, 초보자가 막히는 줄에 이유를 적는다.

### 폴더 구조
```
docs/lesson-plans/stageN.md           # 단계별 교수안
examples/stageN/NN-주제/starter/      # 학생용 빈칸 버전 (TODO 주석으로 빈칸 표시, 빌드는 되도록)
examples/stageN/NN-주제/solution/     # 완성본
```
- starter와 solution은 각각 독립 실행 가능한 Gradle 프로젝트로 만든다.
- 1단계는 개념별 작은 예제, 2단계부터는 게시판 프로젝트(`com.fastcamp.board`)를 단계마다 확장한다.

### 교수안 형식 (차시 = 1시간)
각 차시에 다음 항목을 포함한다.
1. 학습 목표
2. 설명 포인트(비유·그림 설명 포함)
3. 시연 코드(해당 예제 경로 명시)
4. 실습 과제(starter의 TODO와 연결)
5. 확인 질문
6. `> 💡 심화` 박스(선택)

---

## 5. 루트 예제 프로젝트 (`src/`, `com.example.sproject1`)

저장소 루트의 `src/`, `build.gradle`은 수업 계획안 이전에 만든 스프링부트 기초 학습 예제입니다. **아래 규칙은 이 루트 프로젝트에만 적용**하며, `examples/`와 `docs/`는 위 4장 규칙(Boot 4.0.x, `com.fastcamp`)을 따릅니다.

### 프로젝트 개요

스프링부트 입문자를 위한 학습용 예제입니다. 코드는 단순하게 유지하고, 학습자가 읽을 수 있도록 주석과 설명은 한국어로 씁니다.

- Java 17 (설치된 JDK는 21이지만 `build.gradle`의 `options.release = 17`로 17 기준 컴파일)
- Spring Boot 3.5.7, Gradle 8.14.3 (Wrapper 사용, 시스템에 깔린 Gradle 6.0은 쓰지 말 것)
- 패키지 루트: `com.example.sproject1`

### 명령 (Windows PowerShell)

```
.\gradlew.bat bootRun                  # 서버 실행 (http://localhost:8080)
.\gradlew.bat test                     # 전체 테스트
.\gradlew.bat test --tests "*Sproject1ApplicationTests.hello"   # 테스트 하나만
.\gradlew.bat build                    # 빌드 + 테스트, 결과물은 build/libs
.\gradlew.bat clean
```

### 구조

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

### 작업 규칙

- 학습용이므로 새 개념은 한 번에 하나씩 추가하고, 각 클래스 상단 주석에 `[N단계]` 형식으로 무엇을 배우는지 적는다.
- 의존성 주입은 생성자 주입만 사용한다 (`@Autowired` 필드 주입은 테스트 코드에서만).
- 자바 17에서 쓸 수 없는 문법/API(예: 자바 21의 record 패턴, `SequencedCollection`)는 쓰지 않는다.
- Lombok 같은 추가 라이브러리는 사용자가 요청할 때만 넣는다.
- 새 API를 추가하면 `Sproject1ApplicationTests`에 테스트를 같이 추가하고 `README.md`의 학습 순서/호출 예시도 갱신한다.
- 코드를 바꾼 뒤에는 `.\gradlew.bat build`로 테스트 통과를 확인한다.
