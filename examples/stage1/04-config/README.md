# 6차시 — 설정과 프로필 (`04-config`)

## 파일 구성
| 파일 | 내용 |
| :-- | :-- |
| `application.yml` | 공통 설정, 기본 프로필 `dev`, `app.secret: ${APP_SECRET:local-dev-secret}` |
| `application-dev.yml` | 포트 8080, 개발용 메시지 |
| `application-prod.yml` | 포트 8081, 운영용 메시지 (실습 PC 권한 문제로 80 대신 8081) |
| `AppProperties` | `@ConfigurationProperties(prefix = "app")` record |

## 시연 (solution)
1. 그냥 실행 → http://localhost:8080/info → `"profiles":["dev"]`
2. IntelliJ Run Configuration → **Active profiles: `prod`** → http://localhost:8081/info → 메시지·이메일 변경 확인
3. Run Configuration → Environment variables: `APP_SECRET=supersecret123` → 콘솔에 `app.secret = supe****`
   (비밀값은 로그에 앞 4자리만 출력)

터미널에서:
```bash
./gradlew bootRun --args='--spring.profiles.active=prod'
```

## 실습 (starter)
| TODO | 내용 |
| :-- | :-- |
| 1 | `AppProperties`에 `adminEmail` 추가, dev/prod yml에 값 설정 |
| 2 | `/info`에 `profiles`(`Environment#getActiveProfiles()`), `welcomeMessage`, `adminEmail` 추가 |
| 3 | prod 프로필로 실행해 결과 비교 |
