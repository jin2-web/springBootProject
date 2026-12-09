# 3단계 01-jpa-basics — JPA 원리 실험실 (1~4차시)

엔티티 매핑, 영속성 컨텍스트(1차 캐시·변경 감지), 트랜잭션(롤백·전파·내부 호출 함정)을 **API를 호출하고 콘솔 SQL 로그를 보며** 확인하는 예제입니다.

| 폴더 | 내용 |
| :-- | :-- |
| `starter/` | 학생용. `Product` 매핑(2차시), 상품 실험(3차시), `TransferService`의 `@Transactional`(4차시)이 빈칸 |
| `solution/` | 완성본 |

## 실행

Docker Desktop을 먼저 실행해 두세요. `spring-boot-docker-compose`가 `compose.yaml`의 MySQL 8.4 컨테이너를 자동으로 띄우고 접속 정보를 넣어 줍니다.

```powershell
cd solution
.\gradlew.bat bootRun     # http://localhost:8080
.\gradlew.bat test        # 테스트는 Docker 없이 H2 메모리 DB로 실행
```

- DB: `jpabasics` / 사용자 `fastcamp` / 비밀번호 `fastcamp1234` / **포트 3307** (게시판 예제가 3306을 쓰므로 둘을 동시에 띄울 수 있다) (IntelliJ Database 탭이나 DBeaver로 접속해 확인)
- 앱을 꺼도 컨테이너는 계속 실행됩니다(`lifecycle-management: start-only`). 정리: 예제 폴더에서 `docker compose down`

## 실험 API

| 차시 | 요청 | 확인할 것 |
| :--: | :-- | :-- |
| 3 | `POST /demo/members?email=kim@fastcamp.com&nickname=kim` | `insert` 로그 |
| 3 | `GET /demo/members/1/cache` | `em.clear()` 후 두 번 조회 → `select` 1번, `sameInstance: true` |
| 3 | `PATCH /demo/members/1/nickname?value=spring` | `save()` 없이 `update` 실행 (변경 감지) |
| 3 | `PATCH /demo/members/1/nickname-no-tx?value=nope` | 트랜잭션 없음 → `update` 없음, DB 값 그대로 |
| 3 | `POST /demo/products/cache-check` | (solution) 상품으로 같은 실험 |
| 3 | `PATCH /demo/products/1/price?value=2000` / `price-no-tx` | (solution) 변경 감지 O / X |
| 4 | `GET /demo/accounts` | 김철수 100,000 / 이영희 50,000 (시작 시 자동 생성) |
| 4 | `POST /demo/transfer?from=1&to=2&amount=30000` | 정상 이체 |
| 4 | `POST /demo/transfer?from=1&to=2&amount=80000` | 한도(70,000) 초과 → 출금까지 **롤백** |
| 4 | `POST /demo/transfer-no-tx?from=1&to=2&amount=80000` | 트랜잭션 없음 → **출금만 반영, 돈이 사라짐** |
| 4 | `POST /demo/transfer-self-call?from=1&to=2&amount=30000` | `this.transfer()` 내부 호출 → `@Transactional` 무시 |

> 금액이 꼬이면 앱을 재시작하세요. `ddl-auto: create`라 테이블이 새로 만들어집니다.

## 테스트

| 테스트 | 내용 |
| :-- | :-- |
| `PersistenceContextTest` | `@DataJpaTest` — 1차 캐시 동일성, 변경 감지 |
| `TransferServiceTest` | `@SpringBootTest` — 롤백, 트랜잭션 없음, 내부 호출 (starter는 `@Disabled`, 4차시 TODO 후 활성화) |

## Boot 4 주의

- `@DataJpaTest`: `org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest` (의존성 `spring-boot-starter-data-jpa-test`)
- `TestEntityManager`: `org.springframework.boot.jpa.test.autoconfigure.TestEntityManager`
- Hibernate 7 바인딩 파라미터 로그: `org.hibernate.orm.jdbc.bind: trace`
