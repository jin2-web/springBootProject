# 2단계 1~3차시 — 요청 매핑과 파라미터 바인딩 (`01-mapping`)

상품(`Product`) 데이터 3개가 미리 들어 있습니다. Postman으로 요청을 보내며 연습합니다.

## API (solution)
| 메서드 | URI | 설명 | 응답 |
| :--: | :-- | :-- | :--: |
| GET | `/api/products` (`?sort=price`) | 목록 (가격순 정렬 선택) | 200 |
| GET | `/api/products/{id}` | 단건 조회, 없으면 404 | 200 / 404 |
| POST | `/api/products` | 등록 `{"name":"샤프","price":3000}` | 201 + `Location` |
| PUT | `/api/products/{id}` | 수정 | 200 / 404 |
| DELETE | `/api/products/{id}` | 삭제 | 204 |
| GET | `/api/products/search?keyword=&minPrice=&maxPrice=` | 검색 (`@RequestParam`) | 200 |
| GET | `/api/products/{id}/price-in?currency=USD` | 환율 변환 (경로+쿼리+헤더 `X-Client-Version`) | 200 / 400 |

## 시연 포인트
- `POST` 후 Postman **Headers** 탭에서 `Location: /api/products/4` 확인
- `price-in`에서 `currency` 누락 → 400, 지원하지 않는 통화 → 400
- Body를 **raw + Text**로 보내면 → 415 Unsupported Media Type (raw + **JSON**으로 바꿔야 함)

## 실습 (starter)
| TODO | 내용 |
| :-- | :-- |
| 2차시 | `PUT /api/products/{id}` 수정 API (없으면 404) |
| 3차시-1 | 검색에 `maxPrice`(선택) 추가 |
| 3차시-2 | 목록에 `?sort=price` 정렬 추가 |
