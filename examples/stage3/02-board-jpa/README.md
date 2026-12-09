# 3단계 02-board-jpa — 게시판을 MySQL + Spring Data JPA로 (5~14차시)

2단계 `02-board`(메모리 저장)를 JPA로 옮기고 **댓글·좋아요·페이징·검색**을 더한 게시판입니다. Controller와 공통 응답 포맷은 2단계 그대로입니다.

| 폴더 | 내용 |
| :-- | :-- |
| `starter/` | 학생용. `TODO [N차시]` 빈칸, 빌드·테스트 통과. 일부 기능은 일부러 잘못된 상태 |
| `solution/` | 완성본 |

## 실행

```powershell
cd solution
.\gradlew.bat bootRun                                       # MySQL (compose.yaml)
.\gradlew.bat bootRun --args='--spring.profiles.active=postgres'   # PostgreSQL (compose-postgres.yaml)
.\gradlew.bat test                                          # H2, Docker 불필요
```

- Swagger UI: http://localhost:8080/swagger-ui/index.html
- 처음 실행하면 회원 5명, 게시글 30개, 댓글, 좋아요 더미 데이터가 생성됩니다(`app.init-data: true`, 회원이 0명일 때만).
- 컨테이너: MySQL `board-mysql-1`(3306), PostgreSQL `board-postgres-postgres-1`(5432). 포트가 달라 동시에 떠 있어도 되고, 데이터는 각자 따로입니다.
- starter와 solution은 **같은 MySQL DB(`board`)를 공유**합니다. 7차시 TODO(회원 `createdAt` 추가)처럼 기존 데이터가 있는 테이블에 NOT NULL 컬럼이 생기면 DDL이 실패하니, 그때는 `docker compose down -v`로 DB를 비우고 다시 실행하세요. 더미 데이터는 자동으로 다시 생깁니다.

## API

| 메서드 | URI | 설명 |
| :-- | :-- | :-- |
| POST/GET | `/api/members`, `/api/members/{id}` | 회원 가입·목록·조회 |
| PUT/DELETE | `/api/members/{id}` | 닉네임 수정 / 탈퇴 (글·댓글·좋아요가 있으면 409 `MEMBER_HAS_CONTENT`) |
| POST | `/api/posts` | 게시글 작성 `{authorId, title, content}` |
| GET | `/api/posts?page=0&size=10&sort=createdAt,desc&keyword=JPA&authorId=1` | 목록·검색 (Page, 댓글 수·좋아요 수 포함) |
| GET/PUT/DELETE | `/api/posts/{id}` | 상세 / 수정 / 삭제 (댓글 cascade, 좋아요 벌크 삭제) |
| POST | `/api/posts/{postId}/comments` | 댓글 작성 `{authorId, content}` |
| GET | `/api/posts/{postId}/comments?page=0&size=5` | 댓글 목록 (Slice) |
| DELETE | `/api/comments/{id}` | 댓글 삭제 |
| POST | `/api/posts/{postId}/likes` | 좋아요 `{memberId}` (중복 409 `ALREADY_LIKED`) |
| DELETE | `/api/posts/{postId}/likes?memberId=` | 좋아요 취소 (없으면 404 `LIKE_NOT_FOUND`) |
| GET | `/api/demo/n-plus-one/{naive,fetch-join,entity-graph}` | N+1 비교 (`queryCount`: 6 / 1 / 1) |

## starter TODO 지도

| 차시 | 위치 | 할 일 |
| :--: | :-- | :-- |
| 5 | `member/MemberService` | `@Transactional` 설정 — 지금은 닉네임 수정이 DB에 반영되지 않음 |
| 6 | `MemberRepository`, `PostRepository`, `PostService` | `findByEmail`, `search()` JPQL — 지금은 keyword가 무시됨 |
| 7 | `Member`, `MemberResponse`, `MemberControllerTest` | `BaseTimeEntity` 상속, `createdAt` 응답 |
| 8 | `post/Post` | `@ManyToOne` EAGER → LAZY 비교 |
| 9 | `comment/*` | 댓글 목록·삭제 API |
| 10 | `like/*` | 좋아요 취소 API |
| 11 | `PostController.get()` | LAZY 전환 후 `LazyInitializationException` 재현 → Service에서 DTO 변환 |
| 12 | `PostRepository` | `@EntityGraph`로 목록 N+1 해결 (`entity-graph` 데모 6 → 1) |
| 13 | `comment/*` | 댓글 목록 `List` → `Slice` + `Pageable` |
| 14 | `PostRepositoryTest` | 검색·EntityGraph `@DataJpaTest` 작성 |

## Boot 4 주의

- `PropertyReferenceException`(잘못된 sort 필드)은 Spring Data 4에서 `org.springframework.data.core` 패키지로 이동
- `@DataJpaTest`·`TestEntityManager` 패키지와 테스트 starter는 `01-jpa-basics` README 참고
- Hibernate 7: fetch join에 `distinct` 불필요, `generate_statistics`로 쿼리 수 측정
