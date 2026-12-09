# 3단계 교수안 — Spring Data JPA와 데이터베이스 연동 (15시간)

> **대상:** 2단계(인메모리 회원·게시글 REST API)를 마친 학습자
> **환경:** JDK 17, IntelliJ IDEA, Spring Boot 4.0.x(Hibernate 7), Gradle(Groovy), Docker Desktop, MySQL 8(메인), PostgreSQL 16(비교), Postman
> **단계 목표:** JPA의 동작 원리(영속성 컨텍스트, 트랜잭션)를 이해하고, 2단계 게시판을 MySQL + Spring Data JPA로 옮긴 뒤 댓글·좋아요·페이징까지 갖춘 영속성 계층을 설계·구현한다.
> **이전 단계와의 연결:** 2단계 `02-board`에서 **Repository만 교체**하고 Controller는 거의 그대로 둔다.

---

## 차시 구성 한눈에 보기

| 차시 | 주제 | 핵심 키워드 | 예제 경로 |
| :--: | :-- | :-- | :-- |
| 1 | ORM·JPA 개념과 DB 실행 | SQL Mapper vs ORM, JPA·Hibernate·Spring Data JPA, Docker Compose | `examples/stage3/01-jpa-basics` |
| 2 | 엔티티 매핑 기초 | `@Entity`, `@Id`, `@GeneratedValue`, `@Column`, `@Enumerated`, `ddl-auto` | `examples/stage3/01-jpa-basics` |
| 3 | 영속성 컨텍스트 | 1차 캐시, 동일성 보장, 쓰기 지연, 변경 감지, flush, 엔티티 상태 | `examples/stage3/01-jpa-basics` |
| 4 | 트랜잭션 | `@Transactional`, 프록시, `readOnly`, 롤백 규칙, 전파, 내부 호출 함정 | `examples/stage3/01-jpa-basics` |
| 5 | 게시판을 JPA로 전환 | `JpaRepository`, Service `@Transactional`, 변경 감지로 수정 | `examples/stage3/02-board-jpa` |
| 6 | 쿼리 메서드와 `@Query` | 메서드 이름 규칙, JPQL, 파라미터 바인딩, `@Modifying` | `examples/stage3/02-board-jpa` |
| 7 | Auditing | `@MappedSuperclass`, `@CreatedDate`, `@LastModifiedDate`, `@EnableJpaAuditing` | `examples/stage3/02-board-jpa` |
| 8 | 연관관계 기초 (`@ManyToOne`) | 외래 키, 단방향, `FetchType.LAZY` | `examples/stage3/02-board-jpa` |
| 9 | 양방향과 `@OneToMany` — 댓글 | 연관관계 주인, `mappedBy`, 편의 메서드, cascade, orphanRemoval | `examples/stage3/02-board-jpa` |
| 10 | ERD 설계와 좋아요 | 다대다 → 중간 엔티티, 유니크 제약, 좋아요/취소 | `examples/stage3/02-board-jpa` |
| 11 | 지연 로딩·프록시·OSIV | 프록시, `LazyInitializationException`, `open-in-view: false` | `examples/stage3/02-board-jpa` |
| 12 | N+1 문제와 해결 | fetch join, `@EntityGraph`, `default_batch_fetch_size` | `examples/stage3/02-board-jpa` |
| 13 | 페이징과 정렬 | `Pageable`, `Page` vs `Slice`, `@PageableDefault`, `PageResponse` | `examples/stage3/02-board-jpa` |
| 14 | PostgreSQL 전환과 `@DataJpaTest` | 프로필별 DB, 방언 차이, 리포지토리 슬라이스 테스트 | `examples/stage3/02-board-jpa` |
| 15 | 단계 정리와 미니 프로젝트 사전 과제 | 종합 과제, 주제·요구사항·ERD 초안 | (학생 개인 저장소) |

**차시 기본 시간 배분 (60분):** 설명 20분 → 시연 15분 → 실습 20분 → 확인 질문·정리 5분

---

## 3단계 최종 ERD

```mermaid
erDiagram
    MEMBER ||--o{ POST : "작성"
    MEMBER ||--o{ COMMENT : "작성"
    MEMBER ||--o{ POST_LIKE : "누름"
    POST ||--o{ COMMENT : "가짐"
    POST ||--o{ POST_LIKE : "받음"

    MEMBER {
        bigint id PK
        varchar email UK
        varchar password
        varchar nickname
        datetime created_at
        datetime updated_at
    }
    POST {
        bigint id PK
        bigint member_id FK
        varchar title
        text content
        datetime created_at
        datetime updated_at
    }
    COMMENT {
        bigint id PK
        bigint post_id FK
        bigint member_id FK
        varchar content
        datetime created_at
        datetime updated_at
    }
    POST_LIKE {
        bigint id PK
        bigint post_id FK "UK(post_id, member_id)"
        bigint member_id FK
        datetime created_at
    }
```

## 3단계에서 추가·변경되는 API

2단계 API(회원·게시글 CRUD)는 그대로 유지하고 아래를 추가한다. 응답은 모두 `ApiResponse<T>`.

| 기능 | 메서드 | URI | 비고 |
| :-- | :--: | :-- | :-- |
| 게시글 목록 (페이징) | GET | `/api/posts?page=0&size=10&sort=createdAt,desc&keyword=&authorId=` | 응답이 `PageResponse`로 변경, `commentCount`·`likeCount` 포함. 잘못된 `sort` 필드는 400 |
| 게시글 상세 | GET | `/api/posts/{id}` | `commentCount`·`likeCount` 추가 |
| 댓글 작성 | POST | `/api/posts/{postId}/comments` | `{ "authorId", "content" }` → 201 |
| 댓글 목록 | GET | `/api/posts/{postId}/comments?page=0&size=20` | 작성순, `SliceResponse`(전체 개수 없이 `hasNext`) |
| 댓글 삭제 | DELETE | `/api/comments/{commentId}` | 204 |
| 좋아요 | POST | `/api/posts/{postId}/likes` | `{ "memberId" }` → 201, 이미 눌렀으면 409 `ALREADY_LIKED` |
| 좋아요 취소 | DELETE | `/api/posts/{postId}/likes?memberId=` | 204, 누르지 않았으면 404 `LIKE_NOT_FOUND` |
| 회원 탈퇴 | DELETE | `/api/members/{id}` | 글·댓글·좋아요가 있으면 409 `MEMBER_HAS_CONTENT` |
| N+1 비교 (12차시) | GET | `/api/demo/n-plus-one/{naive, fetch-join, entity-graph}` | 실행된 쿼리 수 `queryCount` 반환 |

> `authorId`, `memberId`를 요청으로 받는 것은 임시 방편이다. 4단계에서 **로그인한 사용자 정보(JWT)**로 대체한다.

---

## 1차시. ORM·JPA 개념과 DB 실행

### 학습 목표
- SQL Mapper와 ORM의 차이, JPA·Hibernate·Spring Data JPA의 관계를 설명할 수 있다.
- Docker Compose로 MySQL을 실행하고 스프링 부트와 연결할 수 있다.

### 설명 포인트
- **비유: 통역사.** 자바(객체)와 DB(테이블)는 쓰는 언어가 다르다. ORM은 둘 사이의 통역사로, 개발자는 객체만 다루고 SQL은 통역사가 만든다.
- **패러다임 불일치:** 객체는 참조(`post.getMember()`), 테이블은 외래 키(`member_id`)로 관계를 표현한다. 상속·동일성 비교도 다르다.
- **세 가지 이름 정리**
  | 이름 | 정체 | 비유 |
  | :-- | :-- | :-- |
  | JPA (Jakarta Persistence) | 자바 ORM **표준 명세(인터페이스)** | 운전면허 규정 |
  | Hibernate | JPA **구현체** (Boot 4는 Hibernate 7) | 실제 자동차 |
  | Spring Data JPA | JPA를 더 쉽게 쓰게 해 주는 **스프링 모듈** | 자율주행 기능 |
- **왜 Docker?** 학생마다 MySQL 설치 버전·설정이 달라 생기는 문제를 없앤다. `compose.yaml` 한 파일로 모두 같은 DB를 띄운다.
- **Boot의 Docker Compose 지원:** `spring-boot-docker-compose` 의존성을 넣으면 앱을 실행할 때 `compose.yaml`의 컨테이너를 자동으로 띄우고 접속 정보도 자동 설정한다.

### 시연 (예제: `examples/stage3/01-jpa-basics`)
```yaml
# compose.yaml (프로젝트 루트)
name: jpa-basics            # 컨테이너 묶음 이름 (없으면 폴더 이름이 쓰인다)
services:
  mysql:
    image: mysql:8.4
    environment:
      MYSQL_DATABASE: jpabasics
      MYSQL_USER: fastcamp
      MYSQL_PASSWORD: fastcamp1234
      MYSQL_ROOT_PASSWORD: root1234
      TZ: Asia/Seoul
    ports:
      - "3307:3306"         # PC 3307 → 컨테이너 3306 (게시판 예제는 3306)
```
```groovy
dependencies {
    implementation 'org.springframework.boot:spring-boot-starter-data-jpa'
    runtimeOnly 'com.mysql:mysql-connector-j'
    developmentOnly 'org.springframework.boot:spring-boot-docker-compose' // 실행 시 compose.yaml 자동 기동
}
```
```yaml
# application.yml
spring:
  jpa:
    hibernate:
      ddl-auto: create        # 실행할 때마다 테이블을 새로 만든다 (학습용)
    properties:
      hibernate:
        format_sql: true
logging:
  level:
    org.hibernate.SQL: debug  # 실행되는 SQL 을 로그로 보기
```
1. Docker Desktop 실행 → 앱 실행 → 콘솔에서 `docker compose up` 로그와 `create table` SQL 확인
2. IntelliJ Database 탭(또는 DBeaver)으로 `localhost:3307/jpabasics`(fastcamp / fastcamp1234) 접속해 테이블 확인
   - ⚠️ `name:`을 빼면 Compose 프로젝트 이름이 폴더 이름(`solution`)이 된다. 3단계의 두 예제가 모두 `solution` 폴더라 **같은 컨테이너를 공유**하게 되어 테이블이 섞인다 → 예제마다 `name:`을 붙이고 포트를 나눴다.
3. `docker compose down` 후 다시 실행해도 같은 환경이 뜨는 것 확인

### 실습 과제
- Docker Desktop을 설치하고 `01-jpa-basics` starter를 실행해 MySQL 컨테이너가 뜨는지 확인한다.
- IntelliJ Database 탭으로 접속해 `show tables;`를 실행한다.

### 확인 질문
1. JPA와 Hibernate의 관계를 한 문장으로?
2. `ddl-auto: create`를 운영 서버에서 쓰면 안 되는 이유는?
3. Docker Compose로 DB를 띄우면 좋은 점 2가지는?

> 💡 **심화 — `ddl-auto` 옵션과 운영 환경**
> `create`(매번 새로), `create-drop`, `update`(변경분만 반영), `validate`(엔티티와 테이블이 맞는지 검사만), `none`. 운영에서는 `validate` 또는 `none`을 쓰고, 테이블 변경은 **Flyway**·**Liquibase** 같은 마이그레이션 도구로 SQL 파일을 버전 관리합니다.

---

## 2차시. 엔티티 매핑 기초

### 학습 목표
- 클래스를 테이블에 매핑하는 기본 애너테이션을 사용할 수 있다.
- 기본 키 생성 전략의 차이를 설명할 수 있다.

### 설명 포인트
- **엔티티 = 테이블과 연결된 클래스.** 객체 하나 = 행(row) 하나
- 필수 규칙: `@Entity`, `@Id`, **기본 생성자**(JPA가 리플렉션으로 객체를 만들 때 사용) → `protected`로 막아 외부에서 함부로 못 쓰게
- 주요 애너테이션
  | 애너테이션 | 역할 | 예 |
  | :-- | :-- | :-- |
  | `@Table(name = "member")` | 테이블 이름 지정 | 예약어 회피(`user`, `order`) |
  | `@Id` | 기본 키 | |
  | `@GeneratedValue(strategy = IDENTITY)` | DB의 AUTO_INCREMENT 사용 | MySQL |
  | `@Column(nullable = false, unique = true, length = 100)` | 컬럼 제약 | 이메일 |
  | `@Lob` / `columnDefinition = "TEXT"` | 긴 문자열 | 게시글 본문 |
  | `@Enumerated(EnumType.STRING)` | enum을 문자열로 저장 | `Role.USER` |
  | `@Transient` | DB에 저장하지 않음 | 계산용 필드 |
- **기본 키 전략:** `IDENTITY`(MySQL·PostgreSQL), `SEQUENCE`(PostgreSQL·Oracle), `UUID` — 수업은 `IDENTITY`
- ⚠️ `@Enumerated`의 기본값 `ORDINAL`은 순서 번호(0, 1)로 저장 → enum 순서가 바뀌면 데이터가 꼬인다. **항상 `STRING`**
- Lombok 기준(1단계 예고 회수): 엔티티에 `@Setter`·`@Data` 금지, `@Getter` + `@NoArgsConstructor(access = PROTECTED)` + 의미 있는 변경 메서드

### 시연 (예제: `examples/stage3/01-jpa-basics`)
```java
@Entity
@Table(name = "member")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED) // JPA 용 기본 생성자, 외부 사용 금지
public class Member {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // MySQL AUTO_INCREMENT
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String email;

    @Column(nullable = false, length = 20)
    private String nickname;

    @Enumerated(EnumType.STRING) // "USER", "ADMIN" 문자열로 저장
    @Column(nullable = false, length = 10)
    private Role role;

    public Member(String email, String nickname) {
        this.email = email;
        this.nickname = nickname;
        this.role = Role.USER;
    }

    public void changeNickname(String nickname) {
        this.nickname = nickname;
    }
}
```
- 실행 로그의 `create table member (...)`에서 `not null`, `unique`, `varchar(100)`이 반영된 것을 확인한다.

### 실습 과제
- starter의 `TODO [2차시]`: `product/Product` 엔티티(`id`, `name` 필수 50자, `price` 필수, `status` enum `ON_SALE`/`SOLD_OUT`)를 매핑하고 생성된 DDL을 확인한다.
- `status`를 `ORDINAL`로 바꿔 저장해 보고 DB에 어떤 값이 들어가는지 확인한 뒤 `STRING`으로 되돌린다.

### 확인 질문
1. 엔티티에 기본 생성자가 필요한 이유는? 왜 `protected`로 둘까?
2. `@Enumerated`를 `STRING`으로 써야 하는 이유는?
3. 엔티티에 `@Setter`를 열어 두면 어떤 문제가 생길까?

> 💡 **심화 — 엔티티의 `equals`/`hashCode`**
> 엔티티에 Lombok `@EqualsAndHashCode`를 붙이면 연관 엔티티까지 비교하다 무한 루프나 지연 로딩이 일어날 수 있습니다. 같은 영속성 컨텍스트 안에서는 JPA가 동일성(`==`)을 보장하므로, 대부분 직접 구현하지 않아도 됩니다.

---

## 3차시. 영속성 컨텍스트

### 학습 목표
- 영속성 컨텍스트의 역할(1차 캐시, 동일성 보장, 쓰기 지연, 변경 감지)을 설명할 수 있다.
- 엔티티의 4가지 상태를 구분할 수 있다.

### 설명 포인트
- **비유: 장바구니.** 쇼핑몰에서 담기만 하고(persist) 결제(commit) 버튼을 누를 때 한 번에 주문(SQL)이 나간다. 장바구니 안 물건의 수량을 바꾸면(변경 감지) 결제 시 자동 반영된다.
- **영속성 컨텍스트 = 엔티티를 보관·관리하는 1차 저장소.** 트랜잭션 하나에 하나씩 생긴다(스프링 기본).
- 4가지 기능
  1. **1차 캐시:** 같은 id를 두 번 조회하면 SQL은 한 번
  2. **동일성 보장:** 같은 트랜잭션에서 `findById(1L) == findById(1L)` → `true`
  3. **쓰기 지연:** `persist`해도 바로 INSERT하지 않고 모았다가 flush 시점에 실행
  4. **변경 감지(Dirty Checking):** 엔티티 값을 바꾸기만 하면 commit 시 UPDATE 자동 실행 → **`save()` 다시 호출할 필요 없음**
- **엔티티 상태:** 비영속(new) → 영속(managed) → 준영속(detached) / 삭제(removed)
- **flush:** 영속성 컨텍스트의 변경 내용을 DB에 반영(SQL 실행). commit 직전, JPQL 실행 직전에 자동 발생. flush ≠ commit

### 시연 (예제: `examples/stage3/01-jpa-basics`)
```java
@Slf4j
@Component
@RequiredArgsConstructor
public class PersistenceContextDemo {

    private final EntityManager em;

    @Transactional
    public void firstLevelCache() {
        Member member = new Member("kim@fastcamp.com", "김스프링");
        em.persist(member);                 // 영속 상태. 아직 INSERT 로그가 없을 수도 있다 (IDENTITY 는 예외: 즉시 INSERT)
        em.flush();
        em.clear();                         // 1차 캐시 비우기

        Member a = em.find(Member.class, member.getId()); // SELECT 실행
        Member b = em.find(Member.class, member.getId()); // SELECT 없음 → 1차 캐시
        log.info("a == b ? {}", a == b);                  // true (동일성 보장)
    }

    @Transactional
    public void dirtyChecking(Long id) {
        Member member = em.find(Member.class, id);
        member.changeNickname("스프링고수"); // save() 없이 값만 변경
        log.info("메서드 끝 → commit 시점에 UPDATE 실행");
    }
}
```
- 로그에서 SQL이 찍히는 **시점**을 보며 설명한다. `IDENTITY` 전략은 id를 얻기 위해 `persist` 즉시 INSERT한다는 점을 짚는다.
- 예제의 `DemoController`로 호출하며 시연한다.
  - `POST /demo/members?email=kim@fastcamp.com&nickname=kim` → `GET /demo/members/1/cache` (`select` 1번, `sameInstance: true`)
  - `PATCH /demo/members/1/nickname?value=spring` → `update` 실행, 응답의 `inDb`도 바뀜
  - `PATCH /demo/members/1/nickname-no-tx?value=nope` → `update` 없음, `returned`는 바뀌었지만 `inDb`는 그대로
- `PersistenceContextTest`(`@DataJpaTest`)로 같은 내용을 테스트 코드로 확인한다.

### 실습 과제
- starter의 `TODO [3차시]`: `ProductRepository`·`ProductService`를 만들고 `Product` 2개를 저장한 뒤 `em.clear()` → 같은 상품을 두 번 조회해 SELECT가 몇 번 나가는지 로그로 확인한다.
- 가격을 변경하는 메서드를 `@Transactional` 유무로 각각 실행해 UPDATE가 나가는지 비교한다.

### 확인 질문
1. 같은 트랜잭션에서 같은 id로 두 번 조회하면 SQL은 몇 번 실행될까?
2. 변경 감지가 동작하려면 엔티티가 어떤 상태여야 할까?
3. flush와 commit의 차이는?

> 💡 **심화 — 변경 감지의 원리**
> 엔티티를 영속 상태로 만들 때 Hibernate는 그 순간의 값을 **스냅샷**으로 복사해 둡니다. flush 때 현재 값과 스냅샷을 비교해 달라진 엔티티에 대해 UPDATE를 만듭니다. 기본적으로 모든 컬럼을 UPDATE하며, `@DynamicUpdate`를 붙이면 바뀐 컬럼만 포함합니다.

---

## 4차시. 트랜잭션

### 학습 목표
- `@Transactional`이 프록시로 동작하는 원리와 적용 범위를 설명할 수 있다.
- `readOnly`, 롤백 규칙, 전파의 기본을 이해하고 적절히 사용할 수 있다.

### 설명 포인트
- **트랜잭션 = 전부 성공하거나 전부 취소되는 작업 단위.** 비유: 계좌 이체 — 출금만 되고 입금이 안 되면 안 된다.
- **`@Transactional`은 프록시가 감싸서 동작한다.** 스프링이 Service를 상속한 가짜 객체(프록시)를 빈으로 등록 → 메서드 호출 전 `begin`, 정상 종료 시 `commit`, 예외 시 `rollback`
- 수업 규칙
  - **Service 클래스에 `@Transactional(readOnly = true)`**, 데이터를 바꾸는 메서드에만 `@Transactional`
  - `readOnly = true`: 변경 감지 스냅샷을 만들지 않아 조회 성능이 좋아지고, 실수로 인한 변경을 막는다
- **롤백 규칙:** 기본은 `RuntimeException`(언체크 예외)만 롤백. 체크 예외는 커밋된다 → `rollbackFor`로 지정 가능. 2단계의 `BusinessException`은 `RuntimeException`이라 롤백된다
- **전파(Propagation) 개요:** `REQUIRED`(기본, 기존 트랜잭션에 참여), `REQUIRES_NEW`(항상 새 트랜잭션, 예: 실패 로그는 남기기)
- ⚠️ **함정 3가지**
  1. **내부 호출(self-invocation):** 같은 클래스 안에서 `this.method()`로 부르면 프록시를 거치지 않아 `@Transactional`이 무시된다
  2. `private` 메서드에는 적용되지 않는다
  3. `try-catch`로 예외를 삼키면 롤백되지 않는다

### 시연 (예제: `examples/stage3/01-jpa-basics`)
```java
@Service
@Transactional(readOnly = true) // 기본은 읽기 전용
@RequiredArgsConstructor
public class TransferService {

    private final AccountRepository accountRepository;

    public static final long TRANSFER_LIMIT = 70_000;

    private final AccountRepository accountRepository;

    @Transactional // 쓰기 메서드만 따로
    public void transfer(Long fromId, Long toId, long amount) {
        Account from = accountRepository.findById(fromId).orElseThrow();
        Account to = accountRepository.findById(toId).orElseThrow();
        from.withdraw(amount);  // 잔액 부족이면 IllegalStateException
        validateLimit(amount);  // 7만 원 초과면 IllegalArgumentException → 위의 출금도 함께 롤백
        to.deposit(amount);     // save() 없이 변경 감지로 UPDATE
    }

    // 트랜잭션 없이 실행: save() 마다 즉시 반영 → 출금만 되고 입금은 안 된다
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public void transferWithoutTransaction(Long fromId, Long toId, long amount) { ... }

    // 내부 호출: this.transfer() 는 프록시를 거치지 않아 @Transactional 무시
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public void transferBySelfInvocation(Long fromId, Long toId, long amount) {
        this.transfer(fromId, toId, amount);
    }
}
```
시작 시 `AccountInitializer`가 김철수 100,000원 / 이영희 50,000원 계좌를 만든다. 매 요청 후 두 계좌 잔액이 응답으로 온다.

| 요청 | 결과 |
| :-- | :-- |
| `POST /demo/transfer?from=1&to=2&amount=30000` | 정상 이체 (70,000 / 80,000) |
| `POST /demo/transfer?from=1&to=2&amount=80000` | 한도 초과 → **출금까지 롤백**, 잔액 그대로 |
| `POST /demo/transfer-no-tx?from=1&to=2&amount=80000` | **출금만 반영**, 돈이 사라진다 |
| `POST /demo/transfer-self-call?from=1&to=2&amount=30000` | 예외 없이 끝나지만 **아무것도 반영되지 않음** |

- 콘솔의 `transfer() 트랜잭션 활성화 여부 = true/false` 로그로 프록시를 거쳤는지 확인한다.
- `TransferServiceTest`(`@SpringBootTest`)가 위 네 경우를 검증한다. 테스트 메서드에 `@Transactional`을 붙이지 않은 이유(서비스의 commit/rollback을 그대로 보려고)를 짚는다.

### 실습 과제
- starter의 `TODO [4차시]`: `TransferService`에 `@Transactional(readOnly = true)`와 `transfer()`의 `@Transactional`을 붙이고, 잔액 부족·한도 초과 시 두 계좌 잔액이 모두 그대로인지 확인한다. 끝나면 `TransferServiceTest`의 `@Disabled`를 지우고 5개 테스트가 통과하는지 본다.
- 체크 예외(`Exception`)를 던지도록 바꿔 보고, `rollbackFor = Exception.class` 유무에 따른 차이를 확인한다.

### 확인 질문
1. `@Transactional`이 붙은 메서드를 같은 클래스 안에서 호출하면 어떻게 될까?
2. 조회 메서드에 `readOnly = true`를 붙이는 이유 2가지는?
3. 기본 설정에서 롤백되는 예외의 종류는?

> 💡 **심화 — 트랜잭션은 어디에 둘까?**
> 트랜잭션은 **비즈니스 작업의 단위**와 같아야 하므로 Service 계층에 둡니다. Repository(Spring Data JPA)의 메서드는 이미 각각 트랜잭션이 걸려 있지만, 여러 Repository 호출을 하나로 묶으려면 Service의 `@Transactional`이 필요합니다.

---

## 5차시. 게시판을 JPA로 전환

### 학습 목표
- `JpaRepository`를 상속해 2단계의 메모리 저장소를 교체할 수 있다.
- 계층을 나눈 덕분에 Controller가 바뀌지 않는 것을 확인한다.

### 설명 포인트
- **2단계 회고:** "3단계에서 이 클래스만 교체된다"고 했던 `MemberRepository`가 인터페이스 한 줄이 된다.
- `JpaRepository<엔티티, ID타입>` 상속만으로 `save`, `findById`, `findAll`, `deleteById`, `existsById`, `count` 제공 — **구현 클래스는 스프링이 자동 생성**
- `Member` → 엔티티로: `@Entity`, `@Id @GeneratedValue`, `protected` 기본 생성자. 메모리 저장소용 `assignId()`는 삭제
- Service: 클래스에 `@Transactional(readOnly = true)`, 가입·수정·삭제에 `@Transactional`
- **수정은 변경 감지로:** `member.changeNickname()` 후 `save()` 호출 불필요
- 2단계 `02-board`의 Controller·DTO·`ApiResponse`·예외 처리는 **그대로 복사**

### 시연 (예제: `examples/stage3/02-board-jpa`)
```java
// Before (2단계): Map + AtomicLong 으로 직접 구현한 클래스
// After (3단계): 인터페이스 선언만
public interface MemberRepository extends JpaRepository<Member, Long> {
    boolean existsByEmail(String email); // 6차시: 메서드 이름으로 쿼리 생성
}

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class MemberService {

    private final MemberRepository memberRepository;

    @Transactional
    public MemberResponse join(MemberJoinRequest request) { ... }      // 2단계 코드 그대로

    @Transactional
    public MemberResponse update(Long id, MemberUpdateRequest request) {
        Member member = getMember(id);
        member.changeNickname(request.nickname()); // 변경 감지 → UPDATE 자동
        return MemberResponse.from(member);
    }
}
```
- 2단계 Postman 컬렉션을 그대로 실행 → 모두 통과 → **앱을 재시작해도 데이터가 남는 것**(`ddl-auto: update`)을 확인

### 실습 과제
- starter의 `TODO [5차시]`: `MemberService`에 트랜잭션이 없어 `PUT /api/members/1` 응답은 바뀌지만 다시 조회하면 그대로다. 원인을 설명하고 `@Transactional(readOnly = true)` + 쓰기 메서드 `@Transactional`로 고친다.
- solution의 `Post`·`PostRepository`를 2단계 메모리 버전과 나란히 놓고 무엇이 사라졌는지 비교한다.
- 2단계 Postman 컬렉션으로 게시글 API를 테스트한다.

### 확인 질문
1. `MemberRepository` 인터페이스의 구현 클래스는 누가 만들까?
2. 회원 수정 메서드에서 `save()`를 호출하지 않아도 UPDATE가 되는 이유는?
3. 저장소를 바꿨는데 Controller를 고치지 않아도 되는 이유는?

> 💡 **심화 — `save()`의 두 얼굴**
> `SimpleJpaRepository.save()`는 id가 `null`이면 `persist`(INSERT), 아니면 `merge`를 호출합니다. `merge`는 준영속 엔티티의 값을 영속 엔티티에 **통째로 덮어써** null 필드까지 반영될 수 있으므로, 수정은 변경 감지를 쓰는 것이 안전합니다.

---

## 6차시. 쿼리 메서드와 `@Query`

### 학습 목표
- 메서드 이름 규칙으로 조회 쿼리를 만들 수 있다.
- JPQL로 직접 쿼리를 작성하고 파라미터를 바인딩할 수 있다.

### 설명 포인트
- **쿼리 메서드:** 메서드 이름을 분석해 JPQL을 자동 생성
  | 메서드 | 생성되는 조건 |
  | :-- | :-- |
  | `findByEmail(String email)` | `where email = ?` |
  | `existsByEmail(String email)` | 존재 여부 (`boolean`) |
  | `findByTitleContaining(String keyword)` | `where title like %?%` |
  | `findByMemberIdOrderByIdDesc(Long id)` | 조건 + 정렬 |
  | `countByPostId(Long postId)` | 개수 |
- 이름이 너무 길어지면(`findByTitleContainingOrContentContainingAndMemberId...`) → `@Query`로
- **JPQL = 엔티티를 대상으로 하는 SQL.** 테이블이 아니라 **클래스·필드 이름**을 쓴다 (`select p from Post p where p.title like ...`)
- 파라미터: `:keyword` + `@Param("keyword")`
- 수정·삭제 JPQL은 `@Modifying` 필요. **영속성 컨텍스트를 거치지 않으므로** `clearAutomatically = true` 권장
- 반환 타입: 단건 `Optional<T>`, 여러 건 `List<T>`

### 시연 (예제: `examples/stage3/02-board-jpa`)
```java
public interface PostRepository extends JpaRepository<Post, Long> {

    List<Post> findByMemberIdOrderByIdDesc(Long memberId);

    @Query("""
            select p from Post p
            where p.title like concat('%', :keyword, '%')
               or p.content like concat('%', :keyword, '%')
            order by p.id desc
            """)
    List<Post> search(@Param("keyword") String keyword);
}
```
- 로그에서 생성된 SQL을 확인하고, JPQL의 `Post`(클래스)가 SQL의 `post`(테이블)로 바뀌는 것을 보여 준다.
- 필드 이름 오타(`findByTitel`) → **앱 시작 시점에 에러**가 나는 것을 보여 준다(쿼리 검증).

### 실습 과제
- starter의 `TODO [6차시]`: `MemberRepository.findByEmail()`을 추가하고, `PostRepository.search()`를 JPQL로 작성한 뒤 `PostService`에서 사용한다. (지금 starter는 `?keyword=`를 무시하고 전체 목록을 준다)
- 작성자별 게시글 수를 세는 쿼리 메서드를 만든다.

### 확인 질문
1. JPQL과 SQL의 가장 큰 차이는?
2. 쿼리 메서드 이름에 오타가 있으면 언제 에러가 날까?
3. `@Modifying` 벌크 연산 후 영속성 컨텍스트를 비워야 하는 이유는?

> 💡 **심화 — 동적 쿼리는 어떻게?**
> 검색 조건이 있을 때만 `where`에 넣는 동적 쿼리는 JPQL 문자열로는 지저분해집니다. 실무에서는 **Querydsl**이나 Spring Data의 `Specification`을 많이 씁니다. 6단계 프로젝트에서 필요하면 도입을 검토합니다.

---

## 7차시. Auditing

### 학습 목표
- 생성일·수정일을 공통 부모 클래스와 Auditing으로 자동 관리할 수 있다.

### 설명 포인트
- 모든 테이블에 `created_at`, `updated_at`이 필요하다 → 엔티티마다 반복 작성 X
- **`@MappedSuperclass`:** 테이블은 만들지 않고 필드만 자식 엔티티에 물려주는 부모 클래스
- **Spring Data JPA Auditing**
  - `@EnableJpaAuditing`(설정 클래스)
  - `@EntityListeners(AuditingEntityListener.class)`
  - `@CreatedDate`, `@LastModifiedDate`
- 2단계 `Post`에서 직접 넣던 `LocalDateTime.now()` 코드가 사라진다
- 4단계 예고: `@CreatedBy`(작성자 자동 기록)는 로그인 사용자 정보가 필요하므로 시큐리티 이후에

### 시연 (예제: `examples/stage3/02-board-jpa`)
```java
@Getter
@MappedSuperclass                                   // 테이블 X, 필드만 상속
@EntityListeners(AuditingEntityListener.class)
public abstract class BaseTimeEntity {

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(nullable = false)
    private LocalDateTime updatedAt;
}

@Configuration
@EnableJpaAuditing
public class JpaConfig {
}

@Entity
public class Post extends BaseTimeEntity { ... }
```
- 게시글 수정 후 `updated_at`만 바뀌고 `created_at`은 그대로인지 DB에서 확인
- ⚠️ **실습 전에 꼭 안내:** 회원 데이터가 이미 있는 상태에서 `Member`에 `BaseTimeEntity`를 상속시키면 `ddl-auto: update`가 `alter table member add column created_at datetime(6) not null`을 실행하다 실패한다(MySQL: `Incorrect datetime value: '0000-00-00 00:00:00'`). 경고만 찍고 앱은 뜨지만 회원 API는 500이 난다.
  - 해결: 앱을 끄고 예제 폴더에서 `docker compose down -v`(볼륨까지 삭제) → 재실행하면 테이블과 더미 데이터가 새로 생성된다.
  - 이 실패를 일부러 보여 주고 "기존 데이터가 있는 운영 DB는 `ddl-auto`로 바꾸지 않고 Flyway 같은 마이그레이션 도구로 `default` 값과 함께 변경한다"로 연결한다.

### 실습 과제
- starter의 `TODO [7차시]`: `Member`도 `BaseTimeEntity`를 상속하게 하고, `MemberResponse`에 `createdAt`을 추가한다. (`MemberControllerTest`의 생성자 호출도 수정)

### 확인 질문
1. `@MappedSuperclass`와 `@Entity` 상속의 차이는?
2. `createdAt`에 `updatable = false`를 주는 이유는?

> 💡 **심화 — `@EnableJpaAuditing` 위치**
> 메인 애플리케이션 클래스에 붙이면 `@WebMvcTest` 같은 슬라이스 테스트에서 JPA 빈이 없어 오류가 날 수 있습니다. 그래서 별도 `@Configuration` 클래스(`JpaConfig`)에 둡니다.

---

## 8차시. 연관관계 기초 (`@ManyToOne`)

### 학습 목표
- 외래 키를 객체 참조로 매핑할 수 있다.
- `@ManyToOne`에 지연 로딩을 기본으로 적용할 수 있다.

### 설명 포인트
- **2단계 회고:** `Post.authorId`(숫자) → `Post.member`(객체). `post.getMember().getNickname()`처럼 객체 그래프를 탐색한다.
- **다대일(N:1):** 게시글 여러 개 → 회원 한 명. 외래 키는 항상 **N 쪽 테이블**(`post.member_id`)에 있다.
- `@ManyToOne` + `@JoinColumn(name = "member_id")`
- ⚠️ **`@ManyToOne`의 기본 fetch는 `EAGER`(즉시 로딩)** → 게시글만 조회해도 회원을 함께 조회 → N+1의 원인. **항상 `fetch = FetchType.LAZY`**
- **단방향부터 시작:** `Post → Member`만 있으면 대부분 충분하다. `Member.getPosts()`가 꼭 필요할 때만 양방향(9차시)

### 시연 (예제: `examples/stage3/02-board-jpa`)
```java
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Post extends BaseTimeEntity {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false) // 기본값 EAGER → 반드시 LAZY
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    public Post(Member member, String title, String content) { ... }
}

// PostService.create
Member author = memberRepository.findById(request.authorId())
        .orElseThrow(() -> new BusinessException(ErrorCode.MEMBER_NOT_FOUND));
Post post = postRepository.save(new Post(author, request.title(), request.content()));
```
- DDL에서 `foreign key (member_id) references member` 생성 확인
- `PostResponse.of(post, ...)`에서 `post.getMember().getNickname()` 호출 시 SELECT가 추가로 나가는 것을 로그로 보고 11·12차시로 연결

### 실습 과제
- starter의 `TODO [8차시]`: `Post.member`는 fetch 설정 없이(EAGER) 매핑되어 있다. `GET /api/posts/1`의 SQL을 확인한 뒤 `fetch = FetchType.LAZY`로 바꾸고 무엇이 달라졌는지 비교한다. (2단계 `authorId`가 `Member member`로 바뀐 부분도 함께 읽는다)
- `MemberService.delete()`의 사전 검사를 잠시 주석 처리하고 게시글이 있는 회원을 삭제해 본다. → 외래 키 제약 위반(`DataIntegrityViolationException` → 409 `DATA_CONFLICT`). 검사를 되돌리면 409 `MEMBER_HAS_CONTENT`.

### 확인 질문
1. 게시글과 회원의 관계에서 외래 키는 어느 테이블에 있을까?
2. `@ManyToOne`의 기본 fetch 전략과, 수업에서 LAZY로 바꾸는 이유는?
3. 게시글이 있는 회원을 삭제할 수 없는 이유는? 어떻게 처리할까?

> 💡 **심화 — 회원 탈퇴와 게시글**
> 선택지: ① 게시글이 있으면 탈퇴 불가(409), ② 게시글을 함께 삭제, ③ 회원을 실제 삭제하지 않고 `deleted` 플래그만 바꾸는 **소프트 삭제**. 실무에서는 ③을 많이 쓰며, 수업 예제는 ①을 택합니다.

---

## 9차시. 양방향과 `@OneToMany` — 댓글

### 학습 목표
- 연관관계의 주인과 `mappedBy`를 설명할 수 있다.
- cascade, orphanRemoval로 부모와 자식의 생명주기를 묶을 수 있다.

### 설명 포인트
- **댓글 도메인:** `Comment`는 `Post`(N:1)와 `Member`(N:1)에 속한다.
- **양방향 매핑:** `Post.comments`(`@OneToMany`) ↔ `Comment.post`(`@ManyToOne`)
- **연관관계의 주인 = 외래 키를 관리하는 쪽 = `@ManyToOne` 쪽.** 반대쪽은 `mappedBy`로 "나는 읽기 전용"이라고 표시
  - ⚠️ `post.getComments().add(comment)`만 하고 `comment.post`를 안 넣으면 외래 키가 null → **편의 메서드**로 양쪽을 함께 설정
- **cascade = ALL + orphanRemoval = true:** 게시글을 지우면 댓글도 삭제, 목록에서 빠진 댓글도 삭제. **부모 하나만 자식을 소유할 때만** 사용 (댓글은 게시글 소유 O, 회원은 게시글 소유 X)
- 컬렉션은 필드에서 바로 초기화: `private final List<Comment> comments = new ArrayList<>();`

### 시연 (예제: `examples/stage3/02-board-jpa`)
```java
@Entity
public class Post extends BaseTimeEntity {
    ...
    @OneToMany(mappedBy = "post", cascade = CascadeType.ALL, orphanRemoval = true)
    private final List<Comment> comments = new ArrayList<>();

    public Comment addComment(Member author, String content) { // 편의 메서드
        Comment comment = new Comment(this, author, content);
        comments.add(comment);
        return comment;
    }
}

@Entity
public class Comment extends BaseTimeEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "post_id", nullable = false)
    private Post post;               // 연관관계의 주인

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @Column(nullable = false, length = 500)
    private String content;
}
```
- `POST /api/posts/{postId}/comments` → 게시글 삭제 → 댓글도 함께 DELETE 되는 SQL 확인

### 실습 과제
- starter의 `TODO [9차시]`: 댓글 목록(`GET /api/posts/{postId}/comments`, 이 차시에서는 `List`)과 삭제(`DELETE /api/comments/{id}`) API를 Repository → Service → Controller 순으로 완성한다.
- `cascade`를 빼고 댓글이 있는 게시글을 삭제해 보고 에러를 확인한다.

### 확인 질문
1. 연관관계의 주인은 어느 쪽이며, 그 이유는?
2. `mappedBy` 쪽 컬렉션에만 값을 넣으면 DB에 어떻게 저장될까?
3. `Member`에 `posts`를 `cascade = ALL`로 두면 위험한 이유는?

> 💡 **심화 — 양방향은 꼭 필요할 때만**
> 양방향은 편의 메서드 관리, JSON 직렬화 무한 루프(엔티티를 그대로 응답할 때), 의도치 않은 지연 로딩 같은 비용이 있습니다. 댓글 목록은 `commentRepository.findByPostId()`로도 충분하므로, 양방향은 "부모와 함께 저장·삭제"처럼 생명주기를 묶을 때 선택합니다.

---

## 10차시. ERD 설계와 좋아요

### 학습 목표
- 요구사항에서 ERD를 도출하고, 다대다 관계를 중간 엔티티로 풀 수 있다.
- 유니크 제약으로 중복 데이터를 막을 수 있다.

### 설명 포인트
- **ERD 그리는 순서:** ① 명사 찾기(회원, 게시글, 댓글, 좋아요) → ② 관계와 개수(1:N, N:M) → ③ 속성 → ④ 제약(필수, 유일)
- **다대다(N:M):** 회원 ↔ 게시글의 좋아요. `@ManyToMany`는 중간 테이블에 컬럼(누른 시각 등)을 추가할 수 없어 실무에서 쓰지 않는다 → **중간 엔티티 `PostLike`**로 1:N + N:1
- **같은 회원이 같은 글에 두 번 좋아요 금지:** ① Service에서 `existsByPostIdAndMemberId` 검사 + ② DB 유니크 제약 `@UniqueConstraint(columnNames = {"post_id", "member_id"})` — 동시 요청은 ①만으로 막을 수 없다
- 좋아요 수: `countByPostId()` (12차시에서 목록 조회 시 성능 문제로 연결)
- 사전 과제 안내: **미니 프로젝트 ERD를 이 순서로 직접 그려 15차시에 제출**

### 시연 (예제: `examples/stage3/02-board-jpa`)
```java
@Entity
@Table(name = "post_like",
       uniqueConstraints = @UniqueConstraint(name = "uk_post_like_post_member",
                                             columnNames = {"post_id", "member_id"}))
public class PostLike {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "post_id", nullable = false)
    private Post post;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @CreatedDate
    private LocalDateTime createdAt;
}

// PostLikeService.like
if (postLikeRepository.existsByPostIdAndMemberId(postId, memberId)) {
    throw new BusinessException(ErrorCode.ALREADY_LIKED); // 409
}
postLikeRepository.save(new PostLike(post, member));
```
- 같은 요청을 두 번 → 두 번째는 409. DB에 직접 INSERT를 두 번 시도해 유니크 제약 오류도 보여 준다.

### 실습 과제
- starter의 `TODO [10차시]`: 좋아요 취소(`DELETE /api/posts/{postId}/likes?memberId=`)를 완성한다. 누르지 않은 글이면 404 `LIKE_NOT_FOUND`.
- Postman으로 좋아요(201) → 중복 좋아요(409) → 취소(204) → 다시 취소(404) 흐름을 확인하고, `PostLikeRepositoryTest`를 실행해 본다.
- **사전 과제 시작:** 미니 프로젝트 후보 주제 2개와 각 주제의 핵심 엔티티를 적어 온다.

### 확인 질문
1. `@ManyToMany` 대신 중간 엔티티를 쓰는 이유는?
2. Service의 중복 검사만으로 중복 좋아요를 완벽히 막을 수 없는 이유는?
3. 회원·게시글·좋아요 중 외래 키를 가진 테이블은?

> 💡 **심화 — 좋아요 수를 컬럼으로 저장한다면?**
> 목록마다 `count` 쿼리를 날리는 대신 `post.like_count` 컬럼을 두고 증감할 수 있습니다. 조회는 빨라지지만 동시에 여러 명이 누르면 값이 틀어질 수 있어 `update post set like_count = like_count + 1` 같은 원자적 쿼리나 락이 필요합니다.

---

## 11차시. 지연 로딩·프록시·OSIV

### 학습 목표
- 지연 로딩과 프록시의 동작을 설명할 수 있다.
- `LazyInitializationException`의 원인을 이해하고 OSIV를 끈 상태에서 올바르게 코드를 작성할 수 있다.

### 설명 포인트
- **프록시 = 진짜 엔티티 대신 들어 있는 가짜 객체.** `post.getMember()`는 프록시를 반환하고, `getNickname()`처럼 **실제 값을 쓰는 순간** SELECT가 나간다.
  - 비유: 택배 보관함 번호표. 실제 물건(데이터)은 열어 볼 때 꺼내 온다.
  - `getId()`는 프록시가 이미 알고 있어 SELECT가 나가지 않는다.
- **`LazyInitializationException`:** 트랜잭션(영속성 컨텍스트)이 끝난 뒤 프록시를 초기화하려 할 때 발생
- **OSIV(Open Session In View):** 영속성 컨텍스트를 HTTP 응답이 끝날 때까지 열어 두는 기능. 스프링 부트 기본값 `true`(시작 시 WARN 로그)
  - 켜면: Controller에서도 지연 로딩 가능하지만 **DB 커넥션을 오래 붙잡아** 트래픽이 많을 때 커넥션 부족
  - **수업 규칙: `spring.jpa.open-in-view: false`** → 엔티티 → DTO 변환은 **Service의 트랜잭션 안에서** 끝낸다
- 2단계의 "Service가 DTO를 반환한다" 규칙이 여기서 빛을 발한다

### 시연 (예제: `examples/stage3/02-board-jpa`)
```java
// ❌ Controller 에서 엔티티를 받아 변환 (OSIV false 면 예외)
@GetMapping("/{id}")
public ApiResponse<PostResponse> get(@PathVariable Long id) {
    Post post = postService.findEntityById(id);         // 트랜잭션 종료
    return ApiResponse.ok(PostResponse.of(post, 0, 0)); // post.getMember().getNickname() → LazyInitializationException
}

// ✅ Service 트랜잭션 안에서 DTO 로 변환 (PostService 는 클래스에 @Transactional(readOnly = true))
public PostResponse findById(Long id) {
    Post post = postRepository.findWithMemberById(id)  // 12차시: fetch join 으로 작성자까지 한 번에
            .orElseThrow(() -> new BusinessException(ErrorCode.POST_NOT_FOUND));
    return toResponse(post); // 트랜잭션 안이므로 지연 로딩도 OK
}
```
- `open-in-view`를 `true`/`false`로 바꿔 ❌ 코드의 결과를 비교하고, 시작 로그의 OSIV 경고를 함께 확인한다.
- `post.getMember().getClass()`를 로그로 찍어 `Member$HibernateProxy...` 확인

### 실습 과제
- starter의 `TODO [11차시]`: `PostController.get()`이 일부러 엔티티를 받아 Controller에서 변환한다. 8차시 TODO(LAZY 전환) 후 `GET /api/posts/1` → 500과 콘솔의 `LazyInitializationException`을 확인하고, `postService.findById()`(DTO 반환)를 쓰도록 고친 뒤 `findEntityById()`를 지운다.

### 확인 질문
1. `post.getMember()`만 호출했을 때와 `post.getMember().getNickname()`까지 호출했을 때 SQL 차이는?
2. `LazyInitializationException`이 나는 조건은?
3. OSIV를 끄는 이유는?

> 💡 **심화 — 엔티티를 그대로 JSON으로 응답하면?**
> Jackson이 프록시 객체를 직렬화하려다 오류가 나거나, 양방향 관계에서 무한 루프가 생깁니다. 응답은 항상 DTO로 내보낸다는 2단계 규칙이 이런 문제를 원천 차단합니다.

---

## 12차시. N+1 문제와 해결

### 학습 목표
- N+1 문제가 발생하는 상황을 재현하고 SQL 로그로 확인할 수 있다.
- fetch join, `@EntityGraph`, batch size로 해결하고 각각의 특징을 비교할 수 있다.

### 설명 포인트
- **N+1 = 목록 조회 쿼리 1번 + 목록 개수(N)만큼 연관 엔티티 조회 쿼리.** 게시글 10개 목록 → 작성자 조회 10번 → 총 11번
  - 비유: 반 학생 30명의 보호자 연락처를 알려고 학생마다 따로 전화하는 것 vs 명단을 한 번에 받는 것
- LAZY로 바꿔도 **DTO 변환 시점에 결국 N번** 나간다 → LAZY는 N+1을 "미룰" 뿐, 해결책은 아래 3가지
  | 방법 | 사용법 | 특징 |
  | :-- | :-- | :-- |
  | **fetch join** | `@Query("select p from Post p join fetch p.member")` | SQL 1번. JPQL을 직접 작성 |
  | **`@EntityGraph`** | `@EntityGraph(attributePaths = "member")` | 쿼리 메서드에 애너테이션만. 내부적으로 left join fetch |
  | **batch size** | `default_batch_fetch_size: 100` | `where id in (?, ?, ...)`로 묶어서 조회. 컬렉션·페이징에 유리 |
- ⚠️ **컬렉션(`@OneToMany`) fetch join + 페이징 금지:** 전체 데이터를 메모리로 가져와 페이징한다(Hibernate 경고 `HHH90003004`). 컬렉션은 batch size로 해결
- 좋아요 수·댓글 수처럼 개수만 필요하면 **`count` 쿼리를 한 번에 묶거나** DTO 조회(JPQL `select new ...`)로

### 시연 (예제: `examples/stage3/02-board-jpa`)
```java
public interface PostRepository extends JpaRepository<Post, Long> {

    // ❌ 기본 findAll() → 게시글 N개면 member 조회 N번 추가

    // ✅ 방법 1: fetch join
    @Query("select p from Post p join fetch p.member order by p.id desc")
    List<Post> findAllWithMember();

    // ✅ 방법 2: @EntityGraph — 상속받은 findAll(Pageable) 을 다시 선언해 붙인다
    @Override
    @EntityGraph(attributePaths = "member")
    Page<Post> findAll(Pageable pageable);
}
```
```yaml
spring:
  jpa:
    properties:
      hibernate:
        default_batch_fetch_size: 100   # ✅ 방법 3: 지연 로딩을 IN 쿼리로 묶기 (예제에는 주석으로 들어 있음)
        generate_statistics: true       # 쿼리 수 통계 (데모 API 가 사용)
```
- 데모 API `NPlusOneDemoController`로 더미 데이터(게시글 30개, 작성자 5명)의 쿼리 수를 비교한다.

  | 요청 | `queryCount` |
  | :-- | :--: |
  | `GET /api/demo/n-plus-one/naive` | 6 (게시글 1 + 작성자 5) |
  | `GET /api/demo/n-plus-one/fetch-join` | 1 |
  | `GET /api/demo/n-plus-one/entity-graph` | 1 |
- naive가 31이 아니라 6인 이유: 같은 회원은 **1차 캐시**에서 꺼내므로 서로 다른 작성자 수만큼만 SELECT가 나간다. (작성자가 모두 다르면 1 + N)
- `default_batch_fetch_size` 주석을 풀고 naive를 다시 호출 → 2 (게시글 1 + `where id in (...)` 1)

### 실습 과제
- starter의 `TODO [12차시]`: 게시글 목록 API의 N+1을 재현해 쿼리 수를 세고, `PostRepository`에 `@EntityGraph`를 붙여 해결한다. (`/api/demo/n-plus-one/entity-graph`의 `queryCount` 6 → 1)
- 댓글 목록 API(댓글 → 작성자)의 N+1도 찾아 해결한다.

### 확인 질문
1. N+1에서 "1"과 "N"은 각각 어떤 쿼리일까?
2. 지연 로딩(LAZY)만으로 N+1이 해결되지 않는 이유는?
3. 컬렉션을 fetch join하면서 페이징하면 안 되는 이유는?

> 💡 **심화 — Hibernate 6+의 fetch join과 `distinct`**
> 예전에는 컬렉션을 fetch join하면 부모 행이 중복되어 `select distinct`가 필요했습니다. Hibernate 6부터는 엔티티 중복을 자동으로 제거하므로 `distinct`를 쓰지 않아도 됩니다. 인터넷의 Boot 2 예제와 다른 점입니다.

---

## 13차시. 페이징과 정렬

### 학습 목표
- `Pageable`로 페이지·크기·정렬을 받아 조회할 수 있다.
- `Page`와 `Slice`의 차이를 알고, 공통 페이징 응답 DTO를 만들 수 있다.

### 설명 포인트
- **왜 페이징?** 게시글이 10만 개일 때 `findAll()` → 메모리 부족, 느린 응답
- `GET /api/posts?page=0&size=10&sort=createdAt,desc` → 컨트롤러에서 **`Pageable`** 매개변수로 자동 바인딩 (`page`는 **0부터**)
- `@PageableDefault(size = 10, sort = "createdAt", direction = DESC)`로 기본값
- 반환 타입
  | 타입 | 추가 쿼리 | 제공 정보 | 어울리는 화면 |
  | :-- | :-- | :-- | :-- |
  | `Page<T>` | `count` 쿼리 1번 더 | 전체 개수, 전체 페이지 수 | 페이지 번호 버튼 |
  | `Slice<T>` | 없음 (size+1개 조회) | 다음 페이지 존재 여부 | 무한 스크롤 |
- `Page`를 그대로 JSON으로 내보내면 구조가 길고 불안정 → **`PageResponse<T>`** 로 필요한 것만
- ⚠️ 정렬 필드는 사용자 입력이므로 엔티티에 없는 이름이면 오류 → 허용 목록으로 제한하는 것도 고려
- 검색 + 페이징: 예제의 `search(keyword, pageable)`처럼 `@Query`로 페이징할 때는 `countQuery`를 따로 지정한다 (fetch join·`@EntityGraph`가 count 쿼리에 끼지 않게)

### 시연 (예제: `examples/stage3/02-board-jpa`)
```java
public record PageResponse<T>(List<T> content, int page, int size,
                              long totalElements, int totalPages, boolean hasNext) {
    public static <T> PageResponse<T> from(Page<T> page) {
        return new PageResponse<>(page.getContent(), page.getNumber(), page.getSize(),
                page.getTotalElements(), page.getTotalPages(), page.hasNext());
    }
}

@GetMapping
public ApiResponse<PageResponse<PostSummaryResponse>> list(
        @RequestParam(required = false) Long authorId,
        @RequestParam(required = false) String keyword,
        @ParameterObject // Swagger 에 page, size, sort 입력칸 표시
        @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
    return ApiResponse.ok(postService.search(authorId, keyword, pageable));
}

// PostService.search — 쿼리 4개로 고정: ① 목록+작성자 ② count ③ 댓글 수 ④ 좋아요 수
Page<Post> posts = postRepository.search(keyword, pageable);
List<Long> postIds = posts.getContent().stream().map(Post::getId).toList();
Map<Long, Long> commentCounts = toMap(commentRepository.countByPostIds(postIds)); // group by 한 번
Map<Long, Long> likeCounts = toMap(postLikeRepository.countByPostIds(postIds));
return PageResponse.from(posts.map(post -> PostSummaryResponse.of(post,           // Page.map 으로 DTO 변환
        commentCounts.getOrDefault(post.getId(), 0L), likeCounts.getOrDefault(post.getId(), 0L))));
```
- 더미 게시글 30개를 넣는 `DataInitializer`(`app.init-data: true`, 회원이 없을 때만)로 `page=0,1,2`와 `sort=title,asc`를 시연하고, 로그에서 `limit ?, ?`와 `count` 쿼리를 확인한다.
- `?sort=abc`처럼 없는 필드로 정렬하면 `PropertyReferenceException` → `GlobalExceptionHandler`가 400으로 바꾼다. ⚠️ Spring Data 4(Boot 4)에서 이 예외는 `org.springframework.data.core` 패키지로 옮겨졌다(Boot 3은 `data.mapping`).
- `spring.data.web.pageable.max-page-size: 50`으로 `?size=100000` 같은 요청을 막는다.

### 실습 과제
- starter의 `TODO [13차시]`: 9차시에 만든 댓글 목록을 `Slice` + `Pageable` + `@EntityGraph(attributePaths = "member")`로 바꿔 `?page=0&size=5`로 조회하게 만든다.
- 게시글 목록 1페이지를 조회하고 SQL이 4개(목록, count, 댓글 수, 좋아요 수)인지 로그로 센다. `countByPostIds`의 `select new ...PostCount(...) group by` JPQL을 읽고, 게시글마다 `countByPostId`를 불렀다면 몇 개가 됐을지 계산한다.

### 확인 질문
1. `page=1&size=10`이면 몇 번째부터 몇 번째 게시글일까?
2. `Page`와 `Slice` 중 무한 스크롤에 알맞은 것은? 이유는?
3. `Page` 객체를 그대로 응답하지 않고 `PageResponse`로 감싸는 이유는?

> 💡 **심화 — 커서(No-Offset) 페이징**
> `offset`이 커지면(예: 10만 번째 페이지) DB가 앞의 행을 모두 읽고 버리기 때문에 느려집니다. `where id < :lastId order by id desc limit 10`처럼 마지막으로 본 id를 기준으로 조회하면 페이지가 깊어져도 빠릅니다.

---

## 14차시. PostgreSQL 전환과 `@DataJpaTest`

### 학습 목표
- 프로필로 DB를 바꿔 실행하며 JPA가 DB 차이를 흡수하는 것을 확인할 수 있다.
- `@DataJpaTest`로 리포지토리를 테스트할 수 있다.

### 설명 포인트
- **JPA의 장점: DB를 바꿔도 코드는 그대로.** Hibernate가 **방언(Dialect)**에 맞는 SQL을 만든다(접속 URL을 보고 자동 선택)
- 바꾸는 것: 드라이버 의존성, 접속 정보, `compose.yaml`의 서비스 → **프로필로 분리**
  - `application-mysql.yml` / `application-postgres.yml`
- 차이를 느껴 볼 지점
  | 항목 | MySQL | PostgreSQL |
  | :-- | :-- | :-- |
  | 페이징 SQL | `limit ?, ?` | `offset ? rows fetch first ? rows only` |
  | `TEXT`, 시간 타입 | `text`, `datetime(6)` | `text`, `timestamp(6)` |
  | 문자열 비교 | 대소문자 무시(기본 collation) | **대소문자 구분** (`like` 검색 결과 차이) |
  | 예약어 | `user` 등 | `user` 등 (테이블명 주의) |
- **`@DataJpaTest`:** JPA 관련 빈만 띄우는 슬라이스 테스트. 각 테스트가 끝나면 **자동 롤백**
  - 기본은 내장 DB(H2)로 교체 → 빠르지만 실제 DB와 차이가 있을 수 있음 (심화: Testcontainers)
  - Boot 4는 테스트 starter도 모듈별로 나뉘어 있다 → 예제의 `build.gradle` 기준으로 의존성 추가

### 시연 (예제: `examples/stage3/02-board-jpa`)
```yaml
# compose-postgres.yaml (compose.yaml 과 별도 파일)
services:
  postgres:
    image: postgres:16
    environment:
      POSTGRES_DB: board
      POSTGRES_USER: fastcamp
      POSTGRES_PASSWORD: fastcamp1234
      TZ: Asia/Seoul
    ports:
      - "5432:5432"
```
```yaml
# application-postgres.yml — postgres 프로필이면 이 compose 파일을 사용
spring:
  docker:
    compose:
      file: compose-postgres.yaml
```
- 왜 파일을 나누나? 한 `compose.yaml`에 DB 두 개를 넣으면 `spring-boot-docker-compose`가 접속 정보를 두 개 찾아 어느 DB에 붙을지 정하지 못한다. 드라이버는 `runtimeOnly 'org.postgresql:postgresql'`, URL·방언은 자동 설정.
- 실행: `.\gradlew.bat bootRun --args='--spring.profiles.active=postgres'`
- 테스트는 Docker 없이 H2(`testRuntimeOnly 'com.h2database:h2'`)로 돌아간다. `spring-boot-docker-compose`는 테스트에서 기본적으로 동작하지 않는다.
```java
@DataJpaTest
@Import(JpaConfig.class) // Auditing 설정 포함
class PostLikeRepositoryTest {

    @Autowired PostLikeRepository postLikeRepository;
    @Autowired TestEntityManager em;

    @Test
    void 같은_회원이_같은_글에_두번_좋아요하면_유니크_제약_위반() {
        Member member = em.persist(new Member("kim@fastcamp.com", "pw12345678", "김스프링"));
        Post post = em.persist(new Post(member, "제목", "본문"));
        postLikeRepository.saveAndFlush(new PostLike(post, member));

        assertThatThrownBy(() -> postLikeRepository.saveAndFlush(new PostLike(post, member)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
```
- Active profile을 `postgres`로 바꿔 실행 → 같은 Postman 컬렉션 통과 → 로그의 페이징 SQL 비교
  - MySQL: `limit ?, ?` / PostgreSQL: `offset ? rows fetch first ? rows only` — 같은 JPQL을 Hibernate 방언(Dialect)이 DB마다 다르게 번역한다
  - 두 DB는 각자 다른 컨테이너(`board-mysql-1`, `board-postgres-postgres-1`)라 데이터가 따로 있다. PostgreSQL 첫 실행 때 더미 데이터가 새로 생긴다
  - 검색 대소문자: MySQL은 `keyword=spring`·`Spring` 모두 6건(기본 collation이 대소문자 무시), PostgreSQL은 0건 / 6건(`like`가 대소문자 구분) → 해결책 예: `lower(p.title) like lower(concat('%', :keyword, '%'))`

### 실습 과제
- starter의 `TODO [14차시]`: `PostRepositoryTest`에 `search()`(키워드 검색·count)와 `findByMemberId()`(`@EntityGraph`로 작성자가 초기화됐는지 `Hibernate.isInitialized`)를 검증하는 테스트를 추가한다.
- `postgres` 프로필로 실행해 `keyword=spring`과 `keyword=Spring`의 검색 결과를 MySQL과 비교하고 원인을 적는다.

### 확인 질문
1. DB를 MySQL에서 PostgreSQL로 바꿀 때 Java 코드를 고치지 않아도 되는 이유는?
2. `@DataJpaTest`의 테스트 데이터가 다음 테스트에 남지 않는 이유는?
3. 테스트를 H2로 돌릴 때의 장단점은?

> 💡 **심화 — Testcontainers**
> 테스트 실행 시 Docker로 **진짜 MySQL·PostgreSQL**을 띄워 테스트하는 라이브러리입니다. H2와 실제 DB의 문법·동작 차이로 인한 "테스트는 통과, 운영은 실패"를 막아 줍니다. Boot는 `@ServiceConnection`으로 접속 정보 연결을 자동화합니다(5단계에서 소개).

---

## 15차시. 단계 정리와 미니 프로젝트 사전 과제

### 학습 목표
- 3단계 전체 흐름(엔티티 → 리포지토리 → 트랜잭션 → 연관관계 → 성능)을 종합 과제로 정리한다.
- 미니 프로젝트의 주제·요구사항·ERD 초안을 작성한다.

### 진행 (60분)
1. **복습 퀴즈 (15분):** 아래 확인 질문 + 각 차시 핵심 질문
2. **종합 과제 점검 (25분):** Postman 컬렉션 전체 실행, N+1 쿼리 로그 확인, 짝과 코드 리뷰
3. **사전 과제 안내 (20분):** 템플릿 설명, 좋은 예시·나쁜 예시 공유

### 종합 과제 (3단계 산출물)
starter `examples/stage3/02-board-jpa`의 남은 `TODO`를 모두 완성하고 아래를 만족시킨다.
1. 회원·게시글·댓글·좋아요가 MySQL에 저장되고, 앱을 재시작해도 남아 있다
2. 게시글 목록이 페이징·정렬·검색되며 `commentCount`·`likeCount`를 포함한다
3. 게시글 목록·댓글 목록 API에서 N+1이 발생하지 않는다 (쿼리 수 캡처 첨부)
4. `@DataJpaTest` 2개 이상 통과
5. GitHub `stage3` 브랜치로 push, PR 본문에 ERD 이미지(또는 mermaid) 포함

### 미니 프로젝트 사전 과제 (6단계 준비, 다음 단계 시작 전 제출)
```markdown
# 미니 프로젝트 기획서
## 1. 주제와 한 줄 소개
## 2. 사용자와 핵심 기능 (5개 이내, 우선순위 표시)
## 3. 엔티티와 관계 (ERD — mermaid 또는 이미지)
## 4. 주요 API 목록 (메서드, URI, 설명)
## 5. 예상 어려움과 학습 계획
```
- 평가 기준: 엔티티 3~6개, 1:N 관계 1개 이상, 인증이 필요한 기능 포함(4단계 적용), 2주 안에 구현 가능한 범위
- 예시 주제: 스터디 모집 게시판, 도서 리뷰, 운동 기록, 맛집 북마크, 중고 거래(채팅 제외)

### 확인 질문
1. 요청 하나가 Controller → Service(`@Transactional`) → Repository → DB를 거쳐 응답되기까지 영속성 컨텍스트는 언제 생기고 사라질까?
2. 게시글 목록 API를 만들 때 N+1을 막기 위해 점검할 3가지는?
3. 엔티티 설계 시 지키기로 한 규칙(기본 생성자, Setter, fetch 전략, enum)을 말해 보자.

---

## 3단계 마무리 체크리스트

- [ ] JPA·Hibernate·Spring Data JPA의 관계를 설명하고 Docker Compose로 DB를 실행할 수 있다
- [ ] 엔티티 매핑 규칙(`@Entity`, `@Id`, `@Column`, `@Enumerated(STRING)`, protected 생성자)을 지킬 수 있다
- [ ] 영속성 컨텍스트의 1차 캐시·변경 감지·쓰기 지연을 설명할 수 있다
- [ ] `@Transactional`의 범위·`readOnly`·롤백 규칙·내부 호출 함정을 설명할 수 있다
- [ ] 쿼리 메서드와 `@Query`(JPQL)로 조회할 수 있다
- [ ] Auditing으로 생성·수정 시각을 자동 관리할 수 있다
- [ ] `@ManyToOne`(LAZY), `@OneToMany`(mappedBy, cascade)를 알맞게 매핑할 수 있다
- [ ] 다대다를 중간 엔티티와 유니크 제약으로 설계할 수 있다
- [ ] OSIV를 끈 상태에서 `LazyInitializationException` 없이 DTO로 변환할 수 있다
- [ ] N+1을 재현하고 fetch join·`@EntityGraph`·batch size로 해결할 수 있다
- [ ] `Pageable`로 페이징·정렬하고 `PageResponse`로 응답할 수 있다
- [ ] 프로필로 DB를 바꾸고 `@DataJpaTest`를 작성할 수 있다

**다음 단계 예고:** 4단계에서는 요청 바디로 받던 `authorId`, `memberId`를 없애고, **로그인한 사용자(JWT)**가 글·댓글·좋아요의 주인이 되도록 Spring Security를 적용합니다. 비밀번호도 `PasswordEncoder`로 암호화합니다.
