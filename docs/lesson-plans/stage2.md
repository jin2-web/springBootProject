# 2단계 교수안 — Spring Web MVC와 REST API 설계 (9시간)

> **대상:** 1단계(IoC/DI, 계층 구조, 설정, Lombok)를 마친 학습자
> **환경:** JDK 17, IntelliJ IDEA, Spring Boot 4.0.x, Gradle(Groovy), Postman, Swagger UI
> **단계 목표:** REST 원칙에 맞게 API를 설계하고, DTO·입력값 검증·전역 예외 처리·공통 응답 포맷을 갖춘 회원/게시글 CRUD API를 인메모리로 구현한다.
> **이후 단계와의 연결:** 여기서 만든 `com.fastcamp.board` 프로젝트를 3단계에서 JPA, 4단계에서 시큐리티로 확장한다.

---

## 차시 구성 한눈에 보기

| 차시 | 주제 | 핵심 키워드 | 예제 경로 |
| :--: | :-- | :-- | :-- |
| 1 | HTTP와 REST 설계 원칙 | 메서드, 상태 코드, URI 설계, JSON, Postman | `examples/stage2/01-mapping` |
| 2 | `@RestController`와 요청 매핑 | `@RequestMapping`, `@GetMapping`~`@DeleteMapping`, `ResponseEntity` | `examples/stage2/01-mapping` |
| 3 | 파라미터 바인딩 | `@PathVariable`, `@RequestParam`, `@RequestBody`, `@RequestHeader` | `examples/stage2/01-mapping` |
| 4 | 회원 CRUD API (인메모리) | Controller–Service–Repository, `ConcurrentHashMap`, `AtomicLong` | `examples/stage2/02-board` |
| 5 | DTO 패턴 | 요청/응답 DTO 분리, record, 도메인 노출 문제 | `examples/stage2/02-board` |
| 6 | Bean Validation | `@Valid`, `@NotBlank`, `@Email`, `@Size`, 검증 실패 응답 | `examples/stage2/02-board` |
| 7 | 전역 예외 처리와 공통 응답 포맷 | `@RestControllerAdvice`, `ApiResponse<T>`, `ErrorCode`, 커스텀 예외 | `examples/stage2/02-board` |
| 8 | 게시글 CRUD와 Swagger UI | 연관 데이터(작성자), 검색 파라미터, springdoc OpenAPI | `examples/stage2/02-board` |
| 9 | `@WebMvcTest` 맛보기와 단계 정리 | MockMvc, `@MockitoBean`, Postman 컬렉션, 종합 과제 | `examples/stage2/02-board` |

**차시 기본 시간 배분 (60분):** 설명 20분 → 시연 15분 → 실습 20분 → 확인 질문·정리 5분

---

## 2단계 최종 API 명세 (4~9차시에서 완성)

모든 응답은 7차시에서 정하는 공통 포맷 `ApiResponse<T>`로 감싼다. (`204 No Content` 제외)

| 기능 | 메서드 | URI | 요청 | 성공 응답 |
| :-- | :--: | :-- | :-- | :--: |
| 회원 가입 | POST | `/api/members` | `{ "email", "password", "nickname" }` | 201 |
| 회원 목록 | GET | `/api/members` | – | 200 |
| 회원 단건 조회 | GET | `/api/members/{id}` | – | 200 |
| 회원 정보 수정 | PUT | `/api/members/{id}` | `{ "nickname" }` | 200 |
| 회원 탈퇴 | DELETE | `/api/members/{id}` | – | 204 |
| 게시글 작성 | POST | `/api/posts` | `{ "authorId", "title", "content" }` | 201 |
| 게시글 목록·검색 | GET | `/api/posts?authorId=&keyword=` | 쿼리 파라미터(선택) | 200 |
| 게시글 단건 조회 | GET | `/api/posts/{id}` | – | 200 |
| 게시글 수정 | PUT | `/api/posts/{id}` | `{ "title", "content" }` | 200 |
| 게시글 삭제 | DELETE | `/api/posts/{id}` | – | 204 |

**공통 응답 포맷**
```json
// 성공
{ "success": true, "data": { "id": 1, "email": "kim@fastcamp.com", "nickname": "김스프링" }, "error": null }

// 실패
{ "success": false, "data": null,
  "error": { "code": "INVALID_INPUT", "message": "입력값이 올바르지 않습니다.",
             "fieldErrors": [ { "field": "email", "message": "이메일 형식이 아닙니다." } ] } }
```

---

## 1차시. HTTP와 REST 설계 원칙

### 학습 목표
- HTTP 요청/응답의 구조(메서드, URI, 헤더, 바디, 상태 코드)를 설명할 수 있다.
- REST 원칙에 맞게 자원 중심의 URI를 설계할 수 있다.
- Postman으로 요청을 보내고 응답을 읽을 수 있다.

### 설명 포인트
- **비유: HTTP는 택배 시스템.**
  - 송장(헤더): 받는 곳(URI), 내용물 종류(`Content-Type: application/json`)
  - 상자(바디): 실제 데이터(JSON)
  - 배송 결과(상태 코드): 200 배송 완료, 404 주소 없음, 500 택배사 사고
- **HTTP 메서드 = 동사**
  | 메서드 | 의미 | 예 | 멱등성 |
  | :-- | :-- | :-- | :--: |
  | GET | 조회 | `GET /api/posts/1` | O |
  | POST | 생성 | `POST /api/posts` | X |
  | PUT | 전체 수정(교체) | `PUT /api/posts/1` | O |
  | PATCH | 부분 수정 | `PATCH /api/posts/1` | △ |
  | DELETE | 삭제 | `DELETE /api/posts/1` | O |
- **상태 코드는 앞자리로 읽는다.** 2xx 성공(200, 201, 204), 4xx 클라이언트 잘못(400, 401, 403, 404, 409), 5xx 서버 잘못(500)
- **REST URI 설계 규칙 (URI = 명사, 메서드 = 동사)**
  | ❌ 나쁜 예 | ✅ 좋은 예 |
  | :-- | :-- |
  | `GET /getPosts` | `GET /api/posts` |
  | `POST /createPost` | `POST /api/posts` |
  | `GET /posts/delete?id=1` | `DELETE /api/posts/1` |
  | `GET /api/member/1/post` | `GET /api/members/1/posts` (복수형) |
- JSON 기초: 객체 `{}`, 배열 `[]`, 문자열은 큰따옴표, 키도 큰따옴표

### 시연 (예제: `examples/stage2/01-mapping`)
1. 1단계 `01-hello`를 실행하고 브라우저 개발자 도구(F12) → Network 탭에서 요청/응답 헤더 확인
2. Postman 설치 → Workspace 생성 → `GET http://localhost:8080/hello` 요청
3. `01-mapping`을 실행하고 `GET /api/products`, 존재하지 않는 `GET /api/products/999`의 상태 코드 비교

### 실습 과제
- 아래 기능의 REST API(메서드 + URI + 성공 상태 코드)를 표로 설계한다. → 짝과 비교
  - 도서 목록 조회 / 도서 등록 / 3번 도서 조회 / 3번 도서 삭제 / 3번 도서의 리뷰 목록 조회
- Postman에 `stage2` 컬렉션을 만들고 오늘 보낸 요청을 저장한다.

### 확인 질문
1. `POST /api/posts`로 생성에 성공했을 때 가장 알맞은 상태 코드는?
2. 401과 403의 차이는? (4단계 예고)
3. `GET /deletePost?id=3`이 REST 원칙에 어긋나는 이유 2가지는?

> 💡 **심화 — 멱등성(Idempotency)**
> 같은 요청을 여러 번 보내도 결과(서버 상태)가 같으면 멱등입니다. `DELETE /posts/1`은 두 번 보내도 1번 글이 없는 상태로 같지만, `POST /posts`는 보낼 때마다 글이 하나씩 늘어납니다. 네트워크 오류로 재시도할 때 안전한지 판단하는 기준이 됩니다.

---

## 2차시. `@RestController`와 요청 매핑

### 학습 목표
- `@RestController`와 `@Controller`의 차이를 설명할 수 있다.
- 클래스·메서드 레벨 매핑으로 CRUD URI를 구성할 수 있다.
- `ResponseEntity`로 상태 코드와 헤더를 직접 지정할 수 있다.

### 설명 포인트
- **`@RestController` = `@Controller` + `@ResponseBody`** → 반환값을 화면(HTML)이 아니라 **데이터(JSON)**로 응답
- 객체를 반환하면 **Jackson**이 자동으로 JSON으로 변환한다.
- 클래스에 `@RequestMapping("/api/products")`로 공통 경로를 두고, 메서드에 `@GetMapping`, `@PostMapping`, `@PutMapping`, `@PatchMapping`, `@DeleteMapping`
- **`ResponseEntity<T>` = 상태 코드 + 헤더 + 바디를 담는 상자**
  - `ResponseEntity.ok(body)` → 200
  - `ResponseEntity.created(uri).body(body)` → 201 + `Location` 헤더
  - `ResponseEntity.noContent().build()` → 204
  - `ResponseEntity.notFound().build()` → 404

### 시연 (예제: `examples/stage2/01-mapping`)
```java
@RestController
@RequestMapping("/api/products") // 이 클래스의 모든 URI 앞에 붙는 공통 경로
public class ProductController {

    private final Map<Long, Product> store = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong();

    @GetMapping
    public List<Product> list() {
        return new ArrayList<>(store.values()); // List → JSON 배열
    }

    @GetMapping("/{id}")
    public ResponseEntity<Product> get(@PathVariable Long id) {
        Product product = store.get(id);
        if (product == null) {
            return ResponseEntity.notFound().build(); // 404
        }
        return ResponseEntity.ok(product);            // 200
    }

    @PostMapping
    public ResponseEntity<Product> create(@RequestBody Product request) {
        Long id = sequence.incrementAndGet();
        Product saved = new Product(id, request.name(), request.price());
        store.put(id, saved);
        return ResponseEntity
                .created(URI.create("/api/products/" + id)) // 201 + Location 헤더
                .body(saved);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        store.remove(id);
        return ResponseEntity.noContent().build(); // 204
    }
}

public record Product(Long id, String name, int price) { }
```
- Postman으로 POST → Headers 탭에서 `Location` 확인 → GET → DELETE → 다시 GET(404)

### 실습 과제
- starter의 `TODO`: `PUT /api/products/{id}`로 상품 이름·가격을 수정하는 API를 완성한다. 없는 id면 404.
- 모든 요청을 Postman 컬렉션에 저장한다.

### 확인 질문
1. `@RestController`에서 객체를 반환하면 어떤 형태로 응답될까?
2. 생성 API에서 `Location` 헤더에는 무엇을 담을까?
3. 삭제 성공 시 200 대신 204를 쓰는 이유는?

> 💡 **심화 — 여러 요청이 동시에 오면?**
> 톰캣은 요청마다 다른 스레드로 컨트롤러 메서드를 실행합니다. 컨트롤러는 싱글톤이므로 공유 데이터는 `HashMap` 대신 `ConcurrentHashMap`, `long` 대신 `AtomicLong`을 씁니다. 3단계에서 DB로 바꾸면 이 고민은 DB가 대신합니다.

---

## 3차시. 파라미터 바인딩

### 학습 목표
- 요청의 각 부분(경로, 쿼리스트링, 바디, 헤더)을 알맞은 애너테이션으로 받을 수 있다.
- JSON 요청 바디를 객체로 변환하는 과정과 실패 시 응답을 이해한다.

### 설명 포인트
- **요청의 어느 부분에서 꺼내는가?**
  | 위치 | 예 | 애너테이션 | 주 용도 |
  | :-- | :-- | :-- | :-- |
  | 경로 | `/api/products/3` | `@PathVariable Long id` | 특정 자원 식별 |
  | 쿼리스트링 | `?keyword=펜&minPrice=1000` | `@RequestParam` | 검색·필터·정렬 |
  | 바디(JSON) | `{ "name": "펜", "price": 1000 }` | `@RequestBody` | 생성·수정 데이터 |
  | 헤더 | `X-Client-Version: 1.0` | `@RequestHeader` | 부가 정보, 인증 토큰(4단계) |
- `@RequestParam(required = false)`, `@RequestParam(defaultValue = "0")`
- 쿼리 파라미터가 많으면 객체로 묶어 받는다(`@ModelAttribute`, 생략 가능)
- **JSON → 객체 변환 규칙:** JSON 키 이름 = 필드(record 컴포넌트) 이름. 타입이 안 맞으면(`"price": "abc"`) 400
- ⚠️ 흔한 실수: Postman에서 Body를 **raw + JSON**으로 선택하지 않으면 415 Unsupported Media Type

### 시연 (예제: `examples/stage2/01-mapping`)
```java
// GET /api/products/search?keyword=펜&minPrice=1000
@GetMapping("/search")
public List<Product> search(@RequestParam(required = false) String keyword,
                            @RequestParam(defaultValue = "0") int minPrice) {
    return store.values().stream()
            .filter(p -> keyword == null || p.name().contains(keyword))
            .filter(p -> p.price() >= minPrice)
            .toList();
}

// GET /api/products/1/price-in?currency=USD   (헤더 X-Client-Version 도 함께 받기)
@GetMapping("/{id}/price-in")
public Map<String, Object> priceIn(@PathVariable Long id,
                                   @RequestParam String currency,
                                   @RequestHeader(value = "X-Client-Version", defaultValue = "unknown") String version) {
    ...
}
```
- 필수 파라미터 누락(`currency` 없이 요청) → 400, 바디 JSON 문법 오류 → 400을 직접 보여 준다.

### 실습 과제
- starter의 `TODO`: `GET /api/products/search`에 `maxPrice`(선택)를 추가한다.
- `GET /api/products?sort=price` 처럼 정렬 파라미터를 받아 가격순으로 정렬해 반환한다.

### 확인 질문
1. "3번 상품"을 가리킬 때와 "이름에 '펜'이 들어간 상품"을 찾을 때 각각 어떤 방식으로 받을까?
2. `@RequestBody`를 빠뜨리면 JSON 값은 어떻게 될까?
3. 415 에러가 났다. 가장 먼저 확인할 것은?

> 💡 **심화 — Boot 4의 Jackson 3**
> Boot 4는 JSON 라이브러리로 **Jackson 3**를 사용하며 패키지가 `com.fasterxml.jackson`에서 `tools.jackson`으로 바뀌었습니다(애너테이션 `com.fasterxml.jackson.annotation`은 그대로). 인터넷의 `ObjectMapper` 설정 예제를 그대로 복사하면 import가 맞지 않을 수 있습니다.

---

## 4차시. 회원 CRUD API (인메모리)

### 학습 목표
- 1단계의 계층 구조를 REST API에 적용해 회원 CRUD를 구현할 수 있다.
- 각 계층의 책임(요청 처리 / 비즈니스 로직 / 저장)을 구분할 수 있다.

### 설명 포인트
- **2단계 게시판 프로젝트 시작:** `com.fastcamp.board` — 3단계(JPA), 4단계(시큐리티)까지 계속 키워 간다.
- 패키지 구조: **기능(도메인)별로 나눈다**
  ```
  com.fastcamp.board
  ├─ member/   Member, MemberRepository, MemberService, MemberController, dto/
  ├─ post/     Post, PostRepository, PostService, PostController, dto/
  └─ common/   ApiResponse, ErrorCode, BusinessException, GlobalExceptionHandler
  ```
- 계층별 책임
  | 계층 | 하는 일 | 하지 않는 일 |
  | :-- | :-- | :-- |
  | Controller | URI 매핑, 요청 받기, 상태 코드 결정 | 비즈니스 규칙 판단 |
  | Service | 규칙 검사(이메일 중복 등), 흐름 조합 | HTTP 관련 처리 |
  | Repository | 저장·조회·삭제 | 규칙 판단 |
- `MemberRepository`는 `ConcurrentHashMap` + `AtomicLong`. 3단계에서 **이 클래스만** `JpaRepository`로 교체된다 → 계층을 나눈 이유

### 시연 (예제: `examples/stage2/02-board`)
```java
@Getter
public class Member {
    private Long id;
    private final String email;
    private final String password;   // 지금은 평문, 4단계에서 암호화
    private String nickname;

    public Member(String email, String password, String nickname) { ... }

    void assignId(Long id) { this.id = id; }          // 저장소에서만 호출
    public void changeNickname(String nickname) { this.nickname = nickname; } // setter 대신 의미 있는 메서드
}

@Repository
public class MemberRepository {
    private final Map<Long, Member> store = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong();

    public Member save(Member member) { ... }
    public Optional<Member> findById(Long id) { return Optional.ofNullable(store.get(id)); }
    public List<Member> findAll() { ... }
    public boolean existsByEmail(String email) { ... }
    public void deleteById(Long id) { store.remove(id); }
}
```
- Service의 `join()`에서 이메일 중복이면 예외, Controller는 201 반환
- **이 차시에서는 일부러 `Member`를 그대로 반환** → 응답에 `password`가 노출되는 것을 보여 주고 5차시로 연결 (starter의 `GET /api/members`가 이 상태)

### 실습 과제
- starter의 `TODO [4차시]`: `PUT /api/members/{id}`(닉네임 수정), `DELETE /api/members/{id}`를 완성한다.
- Postman으로 가입 → 목록 → 수정 → 삭제 순서로 테스트한다.

### 확인 질문
1. 이메일 중복 검사는 어느 계층의 책임일까? 이유는?
2. `Member`에 `@Setter` 대신 `changeNickname()`을 둔 이유는?
3. 지금 응답 JSON의 보안 문제는?

> 💡 **심화 — `Optional`을 반환하는 이유**
> `findById`가 `null`을 반환하면 호출하는 쪽에서 null 체크를 잊기 쉽습니다. `Optional<Member>`로 "없을 수도 있음"을 타입으로 드러내고, Service에서 `orElseThrow()`로 처리합니다. Spring Data JPA의 `findById`도 같은 방식입니다(3단계).

---

## 5차시. DTO 패턴

### 학습 목표
- 도메인 객체를 그대로 요청/응답에 쓰면 생기는 문제를 설명할 수 있다.
- 요청 DTO와 응답 DTO를 record로 설계하고 변환할 수 있다.

### 설명 포인트
- **비유: 은행 창구의 신청서와 영수증.** 고객은 내부 장부(도메인)를 직접 만지지 않는다. 신청서(요청 DTO)를 내고, 영수증(응답 DTO)을 받는다.
- 도메인을 그대로 노출하면
  1. **민감 정보 노출:** `password`가 응답에 포함
  2. **원치 않는 값 주입:** 요청 JSON에 `"id": 999`를 넣어 보내면?
  3. **API 스펙이 도메인에 묶임:** 필드 이름을 바꾸면 API 클라이언트가 전부 깨짐
- DTO 이름 규칙(수업 기준): `MemberJoinRequest`, `MemberUpdateRequest`, `MemberResponse`
- **변환 위치:** 응답 DTO에 정적 팩토리 `MemberResponse.from(member)`, 요청 DTO에 `toEntity()`
- record는 불변이고 생성자·getter·`equals`가 자동 → DTO에 딱 맞다

### 시연 (예제: `examples/stage2/02-board`)
```java
public record MemberJoinRequest(String email, String password, String nickname) {
    public Member toEntity() {
        return new Member(email, password, nickname);
    }
}

public record MemberResponse(Long id, String email, String nickname) { // password 없음
    public static MemberResponse from(Member member) {
        return new MemberResponse(member.getId(), member.getEmail(), member.getNickname());
    }
}

// Service: 도메인 ↔ DTO 변환은 Service 경계에서
public MemberResponse join(MemberJoinRequest request) {
    if (memberRepository.existsByEmail(request.email())) { ... }
    Member saved = memberRepository.save(request.toEntity());
    return MemberResponse.from(saved);
}
```
- 4차시 응답과 비교: `password`가 사라지고, 요청에 `"id": 999`를 넣어도 무시된다.

### 실습 과제
- starter의 `TODO [5차시]`: `MemberUpdateRequest(String nickname)`를 만들고 수정 API를 DTO 기반으로 바꾼다.
- 목록 조회도 `List<MemberResponse>`로 반환한다. (힌트: `stream().map(MemberResponse::from).toList()`)

### 확인 질문
1. 도메인 객체를 응답으로 그대로 쓰면 생기는 문제 3가지는?
2. 가입 요청 DTO와 수정 요청 DTO를 하나로 합치지 않는 이유는?
3. DTO를 class 대신 record로 만들면 좋은 점은?

> 💡 **심화 — DTO 변환은 어느 계층에서?**
> 정답은 하나가 아니지만, 수업에서는 **Service가 DTO를 받고 DTO를 반환**합니다. Controller는 HTTP만, Service는 도메인을 감추는 경계 역할을 합니다. 규모가 커지면 MapStruct 같은 매핑 라이브러리를 쓰기도 합니다.

---

## 6차시. Bean Validation

### 학습 목표
- 요청 DTO에 검증 애너테이션을 붙이고 `@Valid`로 검증할 수 있다.
- 검증 실패 시 발생하는 예외와 기본 응답을 이해한다.

### 설명 포인트
- **비유: 입구의 보안 검색대.** 잘못된 값은 Service(주방)까지 들어오기 전에 Controller 입구에서 걸러 낸다.
- 의존성: `spring-boot-starter-validation`
- 자주 쓰는 애너테이션
  | 애너테이션 | 검사 내용 | 예 |
  | :-- | :-- | :-- |
  | `@NotNull` | null 금지 | `authorId` |
  | `@NotBlank` | null, 빈 문자열, 공백만 금지 | `title`, `nickname` |
  | `@Email` | 이메일 형식 | `email` |
  | `@Size(min, max)` | 길이 | `password` 8~20자 |
  | `@Min`, `@Max`, `@Positive` | 숫자 범위 | `price` |
  | `@Pattern(regexp)` | 정규식 | 닉네임 한글·영문만 |
- `message` 속성으로 한글 오류 메시지 지정
- 검증 실패 → `MethodArgumentNotValidException` → 기본 400 응답(내용이 불친절) → 7차시에서 공통 포맷으로 다듬는다.
- **입력 형식 검증(Bean Validation) vs 비즈니스 검증(Service)** 구분: "이메일 형식"은 DTO, "이메일 중복"은 Service

### 시연 (예제: `examples/stage2/02-board`)
```java
public record MemberJoinRequest(
        @NotBlank(message = "이메일은 필수입니다.")
        @Email(message = "이메일 형식이 아닙니다.")
        String email,

        @NotBlank(message = "비밀번호는 필수입니다.")
        @Size(min = 8, max = 20, message = "비밀번호는 8~20자여야 합니다.")
        String password,

        @NotBlank(message = "닉네임은 필수입니다.")
        @Size(max = 10, message = "닉네임은 10자 이하여야 합니다.")
        String nickname) {
    ...
}

@PostMapping
public ResponseEntity<...> join(@Valid @RequestBody MemberJoinRequest request) { ... } // @Valid 필수!
```
- `@Valid`를 빼고 실행 → 검증이 동작하지 않는 것을 보여 준다.
- 잘못된 이메일·짧은 비밀번호로 요청 → 400 + 콘솔 로그의 `MethodArgumentNotValidException`

### 실습 과제
- starter의 `TODO [6차시]`: `MemberUpdateRequest`의 닉네임에 `@NotBlank`, `@Size(max = 10)`을 추가한다.
- Postman으로 실패 케이스 3가지(빈 이메일, 형식 오류, 짧은 비밀번호)를 컬렉션에 저장한다.

### 확인 질문
1. `@NotNull`, `@NotEmpty`, `@NotBlank`의 차이는? (`" "`는 각각 통과할까?)
2. `@Valid`를 빠뜨리면 어떻게 될까?
3. "이미 가입된 이메일"은 Bean Validation으로 검사할 수 있을까?

> 💡 **심화 — 경로 변수·쿼리 파라미터 검증**
> `@PathVariable @Positive Long id`처럼 메서드 매개변수를 직접 검증할 수도 있습니다. 이때 실패 예외는 `HandlerMethodValidationException`이며, 바디 검증(`MethodArgumentNotValidException`)과 다르게 처리해야 합니다.

---

## 7차시. 전역 예외 처리와 공통 응답 포맷

### 학습 목표
- 성공·실패 응답을 하나의 공통 포맷으로 통일할 수 있다.
- `ErrorCode` enum과 커스텀 예외로 비즈니스 오류를 표현할 수 있다.
- `@RestControllerAdvice`로 예외를 한곳에서 처리할 수 있다.

### 설명 포인트
- **왜 공통 포맷?** 프론트엔드 개발자가 모든 API를 같은 방식으로 처리할 수 있다. `success`만 보고 분기
- **비유: 고객센터 상담원.** 각 매장(컨트롤러)에서 문제가 생기면 직접 응대하지 않고 고객센터(`@RestControllerAdvice`)로 넘긴다. 고객센터는 정해진 양식으로 답한다.
- 구성 요소
  | 클래스 | 역할 |
  | :-- | :-- |
  | `ApiResponse<T>` | `success`, `data`, `error`를 담는 공통 응답 record |
  | `ErrorCode` (enum) | 오류 코드·HTTP 상태·기본 메시지 목록 (`MEMBER_NOT_FOUND(404, "회원을 찾을 수 없습니다.")`) |
  | `BusinessException` | `ErrorCode`를 담는 커스텀 런타임 예외 |
  | `GlobalExceptionHandler` | `@RestControllerAdvice` + `@ExceptionHandler`로 예외 → 공통 실패 응답 |
- 처리할 예외
  1. `BusinessException` → `ErrorCode`의 상태·메시지
  2. `MethodArgumentNotValidException` → 400 + `fieldErrors`
  3. `HttpMessageNotReadableException` (JSON 형식 오류) → 400
  4. 그 외 `Exception` → 500 (상세 내용은 로그에만, 응답엔 숨김)
- ⚠️ **함정:** `Exception`을 통째로 잡으면 없는 URL(`NoResourceFoundException`)이나 허용하지 않는 메서드(`HttpRequestMethodNotSupportedException`)까지 **500**이 된다. → 각각 404·405 핸들러를 따로 둔다. 경로 변수 타입 오류(`/api/members/abc`, `MethodArgumentTypeMismatchException`)는 400으로 처리한다.
- ⚠️ 4단계 예고: 시큐리티 **필터**에서 나는 예외는 `@RestControllerAdvice`가 잡지 못한다.

### 시연 (예제: `examples/stage2/02-board`)
```java
public record ApiResponse<T>(boolean success, T data, ErrorBody error) {

    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(true, data, null);
    }

    public static ApiResponse<Void> fail(ErrorCode code, String message, List<FieldErrorBody> fieldErrors) {
        return new ApiResponse<>(false, null, new ErrorBody(code.name(), message, fieldErrors));
    }

    public record ErrorBody(String code, String message, List<FieldErrorBody> fieldErrors) { }
    public record FieldErrorBody(String field, String message) { }
}

@Getter
@RequiredArgsConstructor
public enum ErrorCode {
    INVALID_INPUT(HttpStatus.BAD_REQUEST, "입력값이 올바르지 않습니다."),
    MEMBER_NOT_FOUND(HttpStatus.NOT_FOUND, "회원을 찾을 수 없습니다."),
    DUPLICATE_EMAIL(HttpStatus.CONFLICT, "이미 가입된 이메일입니다."),
    POST_NOT_FOUND(HttpStatus.NOT_FOUND, "게시글을 찾을 수 없습니다."),
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "서버 오류가 발생했습니다.");

    private final HttpStatus status;
    private final String message;
}

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiResponse<Void>> handleBusiness(BusinessException e) {
        ErrorCode code = e.getErrorCode();
        return ResponseEntity.status(code.getStatus())
                .body(ApiResponse.fail(code, e.getMessage(), List.of()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> handleValidation(MethodArgumentNotValidException e) {
        List<ApiResponse.FieldErrorBody> fieldErrors = e.getBindingResult().getFieldErrors().stream()
                .map(fe -> new ApiResponse.FieldErrorBody(fe.getField(), fe.getDefaultMessage()))
                .toList();
        return ResponseEntity.badRequest()
                .body(ApiResponse.fail(ErrorCode.INVALID_INPUT, ErrorCode.INVALID_INPUT.getMessage(), fieldErrors));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleUnexpected(Exception e) {
        log.error("예상하지 못한 오류", e); // 원인은 로그에만 남기고 응답에는 숨긴다
        return ResponseEntity.internalServerError()
                .body(ApiResponse.fail(ErrorCode.INTERNAL_ERROR, ErrorCode.INTERNAL_ERROR.getMessage(), List.of()));
    }
}
```
- Service: `memberRepository.findById(id).orElseThrow(() -> new BusinessException(ErrorCode.MEMBER_NOT_FOUND))`
- Controller는 이제 `try-catch` 없이 **성공 흐름만** 작성한다.

### 실습 과제
- starter의 `TODO [7차시]`
  1. 회원 API의 성공 응답을 모두 `ApiResponse.ok(...)`로 감싼다.
  2. 이메일 중복 시 `DUPLICATE_EMAIL`(409)을 던지고, Postman으로 확인한다.
  3. `HttpMessageNotReadableException` 핸들러를 추가해 JSON 형식 오류도 공통 포맷으로 응답한다.

### 확인 질문
1. `ErrorCode`를 enum으로 관리하면 좋은 점은?
2. 500 에러 응답에 예외 메시지(스택 트레이스)를 그대로 보여 주면 안 되는 이유는?
3. 이메일 중복에 400 대신 409를 쓰는 이유는?

> 💡 **심화 — 표준 오류 포맷 `ProblemDetail` (RFC 9457)**
> 스프링은 표준 오류 형식 `ProblemDetail`(`type`, `title`, `status`, `detail`)을 지원합니다(`spring.mvc.problemdetails.enabled=true`). 수업에서는 성공·실패를 같은 구조로 다루기 쉬운 `ApiResponse`를 쓰지만, 공개 API에서는 표준 포맷을 쓰는 팀도 많습니다.

---

## 8차시. 게시글 CRUD와 Swagger UI

### 학습 목표
- 회원과 연결된 게시글 CRUD를 지금까지의 패턴(DTO·검증·공통 응답)으로 구현할 수 있다.
- springdoc OpenAPI로 Swagger UI를 띄우고 API를 문서화·테스트할 수 있다.

### 설명 포인트
- 게시글은 작성자(`authorId`)를 가진다 → 작성 시 **회원 존재 여부를 Service에서 확인** (`MemberRepository` 주입)
- 응답 DTO에 작성자 닉네임 포함: `PostResponse(id, title, content, authorId, authorNickname, createdAt)`
- 검색: `GET /api/posts?authorId=1&keyword=스프링` → `@RequestParam(required = false)` 두 개
- 3단계 예고: 지금은 `authorId`(숫자)로 연결하지만, JPA에서는 `Post`가 `Member` 객체를 참조한다(`@ManyToOne`).
- **Swagger UI:** 코드에서 API 문서를 자동 생성하고, 브라우저에서 바로 요청까지 보낼 수 있는 도구
  - 의존성: `org.springdoc:springdoc-openapi-starter-webmvc-ui:3.0.3` (**Boot 4.0.x는 springdoc 3.0.x**. 3.1.x는 Boot 4.1, 3.2.x는 Boot 4.2용이므로 버전을 맞춘다)
  - 접속: `http://localhost:8080/swagger-ui/index.html`, 명세 JSON: `/v3/api-docs`
  - `@Tag(name = "회원")`, `@Operation(summary = "회원 가입")`, DTO에 `@Schema(example = "kim@fastcamp.com")`
- Postman vs Swagger: Swagger는 **문서 + 간단 테스트**, Postman은 **시나리오·환경 변수·자동화**

### 시연 (예제: `examples/stage2/02-board`)
```java
@Tag(name = "게시글", description = "게시글 CRUD API")
@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;

    @Operation(summary = "게시글 목록·검색", description = "authorId, keyword 로 필터링 (둘 다 선택)")
    @GetMapping
    public ApiResponse<List<PostResponse>> list(@RequestParam(required = false) Long authorId,
                                                @RequestParam(required = false) String keyword) {
        return ApiResponse.ok(postService.search(authorId, keyword));
    }

    @Operation(summary = "게시글 작성")
    @PostMapping
    public ResponseEntity<ApiResponse<PostResponse>> create(@Valid @RequestBody PostCreateRequest request) {
        PostResponse response = postService.create(request);
        return ResponseEntity.created(URI.create("/api/posts/" + response.id()))
                .body(ApiResponse.ok(response));
    }
    ...
}
```
```yaml
# application.yml
springdoc:
  swagger-ui:
    operations-sorter: method   # 메서드(GET/POST...) 순 정렬
```
- Swagger UI에서 회원 가입 → 게시글 작성 → 목록 검색 → 없는 작성자로 작성(404) 순서로 시연

### 실습 과제
- starter의 `TODO [8차시]`: 게시글 수정(`PUT /api/posts/{id}`)·삭제(`DELETE`)를 완성한다.
- 회원 API에도 `@Tag`, `@Operation`을 붙이고, `MemberJoinRequest`에 `@Schema(example = ...)`를 추가해 Swagger에서 예시 값이 보이게 한다.

### 확인 질문
1. 게시글 작성 시 작성자 존재 여부는 어느 계층에서 확인할까?
2. Swagger UI 주소와 명세 JSON 주소는?
3. 운영 서버에서 Swagger UI를 그대로 열어 두면 생길 수 있는 문제는?

> 💡 **심화 — 운영 환경에서 Swagger 끄기**
> `application-prod.yml`에 `springdoc.api-docs.enabled: false`, `springdoc.swagger-ui.enabled: false`를 두면 운영에서는 문서가 노출되지 않습니다. 5단계에서 JWT 인증 헤더 설정과 함께 문서를 다듬습니다.

---

## 9차시. `@WebMvcTest` 맛보기와 단계 정리

### 학습 목표
- `@WebMvcTest`와 MockMvc로 컨트롤러를 서버 실행 없이 테스트할 수 있다.
- 2단계 전체 흐름(요청 → 검증 → 서비스 → 공통 응답/예외)을 설명할 수 있다.

### 설명 포인트
- **왜 테스트?** Postman으로 매번 손으로 누르는 대신, 코드로 저장해 두고 언제든 1초 만에 다시 확인
- **`@WebMvcTest` = 웹 계층만 띄우는 가벼운 테스트(슬라이스 테스트)**
  - 컨트롤러, `@RestControllerAdvice`, 검증, JSON 변환만 로드
  - Service는 로드되지 않음 → **`@MockitoBean`으로 가짜(Mock)를 넣는다**
  - Boot 4: `@MockBean`은 제거됨 → `@MockitoBean` 사용
- MockMvc 문법: `perform(요청)` → `andExpect(검증)`
  - `status().isCreated()`, `jsonPath("$.data.email").value("...")`
- 5단계에서 Service 단위 테스트, `@DataJpaTest`, 시큐리티 테스트로 확장한다.

### 시연 (예제: `examples/stage2/02-board`)
```java
@WebMvcTest(MemberController.class) // MemberController 와 웹 관련 빈만 로드
class MemberControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean // 스프링 빈 자리에 Mockito 가짜 객체를 넣는다
    MemberService memberService;

    @Test
    void 회원가입_성공시_201과_회원정보를_반환한다() throws Exception {
        given(memberService.join(any()))
                .willReturn(new MemberResponse(1L, "kim@fastcamp.com", "김스프링"));

        mockMvc.perform(post("/api/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"kim@fastcamp.com","password":"password123","nickname":"김스프링"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.email").value("kim@fastcamp.com"));
    }

    @Test
    void 이메일_형식이_틀리면_400과_필드_오류를_반환한다() throws Exception {
        mockMvc.perform(post("/api/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"wrong","password":"password123","nickname":"김스프링"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("INVALID_INPUT"))
                .andExpect(jsonPath("$.error.fieldErrors[0].field").value("email"));
    }
}
```
- 테스트를 실행하고, 일부러 기대값을 틀리게 바꿔 실패 메시지를 읽는 법을 보여 준다.

### 실습 과제 — 2단계 종합
1. starter의 `TODO [9차시]`: 존재하지 않는 회원 조회 시 404와 `MEMBER_NOT_FOUND`를 반환하는지 검증하는 테스트를 작성한다.
2. Postman 컬렉션 `stage2`를 회원·게시글 폴더로 정리하고, 정상·실패 케이스를 모두 포함해 **Export**한다.
3. 완성본을 GitHub에 `stage2` 브랜치로 push하고 PR을 만든다. (Postman 컬렉션 JSON 포함)

### 확인 질문
1. `@WebMvcTest`에서 Service를 `@MockitoBean`으로 넣는 이유는?
2. `@SpringBootTest`와 `@WebMvcTest`의 차이는? (5단계에서 자세히)
3. 요청 하나가 들어와 공통 실패 응답이 나가기까지의 흐름을 순서대로 말해 보자.

> 💡 **심화 — 요청 처리 흐름 (DispatcherServlet)**
> 요청 → 톰캣 → **DispatcherServlet**(프론트 컨트롤러) → 핸들러 매핑(어느 컨트롤러?) → 인자 바인딩·검증(`@RequestBody`, `@Valid`) → 컨트롤러 → 반환값을 JSON으로 변환(`HttpMessageConverter`) → 응답. 예외가 나면 DispatcherServlet이 `@RestControllerAdvice`에 넘깁니다. 4단계의 시큐리티 필터는 이 DispatcherServlet **앞**에서 동작합니다.

---

## 2단계 마무리 체크리스트

- [ ] HTTP 메서드·상태 코드를 구분하고 REST 원칙에 맞게 URI를 설계할 수 있다
- [ ] `@RestController`, 요청 매핑, `ResponseEntity`로 CRUD API를 만들 수 있다
- [ ] `@PathVariable`, `@RequestParam`, `@RequestBody`, `@RequestHeader`를 구분해 쓸 수 있다
- [ ] 요청/응답 DTO를 분리하고 도메인 노출 문제를 설명할 수 있다
- [ ] Bean Validation으로 입력값을 검증할 수 있다
- [ ] `@RestControllerAdvice`와 `ApiResponse`로 예외·응답 포맷을 통일할 수 있다
- [ ] Swagger UI와 Postman으로 API를 문서화·테스트할 수 있다
- [ ] `@WebMvcTest`로 컨트롤러 테스트를 작성할 수 있다

**다음 단계 예고:** 3단계에서는 `MemberRepository`, `PostRepository`의 `Map`을 **MySQL + Spring Data JPA**로 교체합니다. Controller와 Service 코드는 거의 그대로 둔 채 저장소만 바뀌는 것을 확인합니다.
