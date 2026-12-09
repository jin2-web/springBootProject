# 3단계 예제 모음

교수안: [`docs/lesson-plans/stage3.md`](../../docs/lesson-plans/stage3.md)

| 차시 | 예제 | 패키지 | 내용 |
| :--: | :-- | :-- | :-- |
| 1~4 | [`01-jpa-basics`](01-jpa-basics) | `com.fastcamp.jpabasics` | 엔티티 매핑, 영속성 컨텍스트(1차 캐시·변경 감지), 트랜잭션(롤백·전파·내부 호출) 실험 |
| 5~14 | [`02-board-jpa`](02-board-jpa) | `com.fastcamp.board` | 2단계 게시판을 JPA로 전환, 댓글·좋아요, OSIV, N+1, 페이징, PostgreSQL 전환, `@DataJpaTest` |

- Spring Boot 4.0.10(Hibernate 7, Spring Data 4), Gradle 9 (Groovy), `options.release = 17`
- **실행에는 Docker Desktop이 필요합니다.** `spring-boot-docker-compose`가 `compose.yaml`의 MySQL 8.4를 자동으로 띄웁니다.
- **테스트는 Docker 없이** H2 메모리 DB로 실행됩니다(`.\gradlew.bat test`).
- 공통 문제 해결은 [1단계 README](../stage1/README.md#공통-문제-해결)를 참고하세요.

## Docker 관련 문제 해결

| 증상 | 해결 |
| :-- | :-- |
| `Unable to start docker` / `docker: command not found` | Docker Desktop을 실행하고 작업 표시줄 고래 아이콘이 *Running*이 될 때까지 기다린다 |
| `Bind for 0.0.0.0:3306 failed: port is already allocated` | PC에 설치된 MySQL 서비스를 중지하거나 `compose.yaml`의 포트를 `"3307:3306"`으로 바꾼다 |
| 접속 직후 `Communications link failure` | 첫 실행은 이미지 다운로드·초기화로 오래 걸린다. 잠시 후 다시 실행 |
| 콘솔에 `Error executing DDL "alter table ... add column ... not null"`, `Incorrect datetime value: '0000-00-00 00:00:00'` 후 API 500 | 데이터가 있는 테이블에 NOT NULL 컬럼을 추가하려다 실패한 것. 앱을 끄고 예제 폴더에서 `docker compose down -v`(볼륨 삭제) 후 다시 실행 |
| 컨테이너 확인·정리 | `docker ps`로 확인 (`jpa-basics-mysql-1`:3307, `board-mysql-1`:3306, `board-postgres-postgres-1`:5432). 정리는 해당 예제 폴더에서 `docker compose down`, PostgreSQL은 `docker compose -f compose-postgres.yaml down` |
