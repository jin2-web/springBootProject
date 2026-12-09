# 2단계 4~9차시 — 게시판 REST API (`02-board`)

회원·게시글 CRUD를 인메모리로 구현합니다. 3단계에서 저장소만 JPA로 바꿉니다.

- Swagger UI: http://localhost:8080/swagger-ui/index.html
- 의존성: `webmvc`, `validation`, `lombok`, `springdoc-openapi-starter-webmvc-ui:3.0.3` (Boot 4.0.x용)

## 패키지 구조
```
com.fastcamp.board
├─ common/   ApiResponse, ErrorCode, BusinessException, GlobalExceptionHandler
├─ config/   OpenApiConfig (Swagger 문서 정보)
├─ member/   Member, MemberRepository, MemberService, MemberController, dto/
└─ post/     Post, PostRepository, PostService, PostController, dto/
```

## API (solution)
| 기능 | 메서드 | URI | 성공 | 대표 실패 |
| :-- | :--: | :-- | :--: | :-- |
| 회원 가입 | POST | `/api/members` | 201 | 400 `INVALID_INPUT`, 409 `DUPLICATE_EMAIL` |
| 회원 목록 | GET | `/api/members` | 200 | |
| 회원 조회 | GET | `/api/members/{id}` | 200 | 404 `MEMBER_NOT_FOUND`, 400(`/abc`) |
| 회원 수정 | PUT | `/api/members/{id}` | 200 | 400, 404 |
| 회원 탈퇴 | DELETE | `/api/members/{id}` | 204 | 404 |
| 게시글 작성 | POST | `/api/posts` | 201 | 400, 404 `MEMBER_NOT_FOUND`(없는 작성자) |
| 게시글 목록·검색 | GET | `/api/posts?authorId=&keyword=` | 200 | |
| 게시글 조회 | GET | `/api/posts/{id}` | 200 | 404 `POST_NOT_FOUND` |
| 게시글 수정 | PUT | `/api/posts/{id}` | 200 | 400, 404 |
| 게시글 삭제 | DELETE | `/api/posts/{id}` | 204 | 404 |

그 밖에: 잘못된 JSON → 400 `INVALID_JSON`, 없는 URL → 404 `RESOURCE_NOT_FOUND`, 허용하지 않는 메서드 → 405 `METHOD_NOT_ALLOWED`

```json
{ "success": false, "data": null,
  "error": { "code": "INVALID_INPUT", "message": "입력값이 올바르지 않습니다.",
             "fieldErrors": [ { "field": "email", "message": "이메일 형식이 아닙니다." } ] } }
```

## 실습 (starter)
starter는 그대로 실행되며, 아래 **문제 상황**을 직접 확인한 뒤 TODO로 고칩니다.

| 차시 | TODO | 시작 상태 (문제 상황) |
| :--: | :-- | :-- |
| 4 | 회원 수정·탈퇴 API (`MemberService`, `MemberController`) | `PUT`/`DELETE /api/members/{id}` → 405 |
| 5 | `MemberUpdateRequest` 생성, 목록을 `List<MemberResponse>`로 | `GET /api/members`에 **`password` 노출** |
| 6 | `MemberUpdateRequest`에 `@NotBlank`, `@Size` | |
| 7 | 회원 응답을 `ApiResponse.ok()`로 감싸기, 이메일 중복 → 409, JSON 오류 핸들러 | 같은 이메일로 **중복 가입됨**, 잘못된 JSON → **500** |
| 8 | 게시글 수정·삭제, 회원 API에 `@Tag`/`@Operation`/`@Schema` | `PUT /api/posts/1` → 405 |
| 9 | `MemberControllerTest`에 404 테스트 추가 | |

**테스트로 채점하기:** `MemberControllerTest`의 가입 성공 테스트는 `@Disabled` 상태입니다. 7차시 TODO를 마친 뒤 `@Disabled`를 지우고 실행해 통과하면 성공입니다.

```bash
./gradlew test     # Windows: gradlew.bat test
```
