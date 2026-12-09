# 1단계 교수안 — 스프링 부트 입문 및 핵심 원리 (7시간)

> **대상:** Java 문법(클래스, 인터페이스, 컬렉션)을 아는 학습자
> **환경:** JDK 17, IntelliJ IDEA, Spring Boot 4.0.x, Gradle(Groovy), 기본 패키지 `com.fastcamp.<주제>`
> **단계 목표:** 스프링 부트 프로젝트를 직접 만들어 실행하고, IoC/DI로 계층별 객체를 조립하며, 설정·프로필·로깅을 다룰 수 있다.

---

## 차시 구성 한눈에 보기

| 차시 | 주제 | 핵심 키워드 | 예제 경로 |
| :--: | :-- | :-- | :-- |
| 1 | 프레임워크 개념과 첫 실행 | 라이브러리 vs 프레임워크, Spring Initializr | `examples/stage1/01-hello` |
| 2 | 프로젝트 구조와 Gradle | `build.gradle`, 의존성, `@SpringBootApplication`, 자동 설정 | `examples/stage1/01-hello` |
| 3 | Git/GitHub 기초 | commit, branch, push, PR, `.gitignore` | (학생 개인 저장소) |
| 4 | IoC와 DI | 제어의 역전, 생성자 주입, 스프링 컨테이너 | `examples/stage1/02-di` |
| 5 | 빈 등록과 계층 구조 | `@Component`/`@Service`/`@Repository`, `@Bean`, `@Qualifier`, 스코프·생명주기 | `examples/stage1/03-layered` |
| 6 | 설정과 프로필 | `application.yml`, `@ConfigurationProperties`, `dev`/`prod`, 환경변수 | `examples/stage1/04-config` |
| 7 | Lombok, 로깅, 단계 정리 | `@RequiredArgsConstructor`, `@Slf4j`, 로그 레벨, 종합 과제 | `examples/stage1/05-lombok-logging` |

**차시 기본 시간 배분 (60분):** 설명 20분 → 시연 15분 → 실습 20분 → 확인 질문·정리 5분

---

## 1차시. 프레임워크 개념과 첫 실행

### 학습 목표
- 라이브러리와 프레임워크의 차이를 한 문장으로 설명할 수 있다.
- Spring Initializr로 프로젝트를 만들고 IntelliJ에서 실행할 수 있다.

### 설명 포인트
- **비유: 라이브러리는 공구함, 프레임워크는 조립 라인.**
  - 라이브러리: 내가 필요할 때 공구(메서드)를 꺼내 쓴다. → *내가* 흐름을 제어한다.
  - 프레임워크: 정해진 라인 위에 내가 부품(클래스)만 끼워 넣는다. → *프레임워크가* 흐름을 제어한다.
- **Spring vs Spring Boot**
  - Spring: 객체 관리(IoC/DI), 웹, 데이터 접근 등을 제공하는 거대한 프레임워크
  - Spring Boot: Spring을 **설정 없이 바로 실행**할 수 있게 해 주는 도구 (내장 톰캣, 자동 설정, starter 의존성)
- 오늘 만들 것: 브라우저에서 `http://localhost:8080/hello` 를 열면 인사말이 나오는 서버

### 시연 (예제: `examples/stage1/01-hello`)
1. https://start.spring.io 접속 → Project: **Gradle - Groovy**, Language: Java, Spring Boot: **4.0.x**, Java: **17**
2. Group: `com.fastcamp`, Artifact: `hello`, Package name: `com.fastcamp.hello`
3. Dependencies: **Spring Web** 추가 → Generate → 압축 해제 → IntelliJ에서 `build.gradle` 열기
4. 컨트롤러 하나 작성 후 `HelloApplication`의 ▶ 실행

```java
package com.fastcamp.hello;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController // 이 클래스가 웹 요청을 받는다는 표시 (2단계에서 자세히)
public class HelloController {

    @GetMapping("/hello") // 브라우저에서 /hello 로 오면 이 메서드 실행
    public String hello() {
        return "안녕하세요, 스프링 부트!";
    }
}
```

5. 콘솔의 `Tomcat started on port 8080` 로그 확인 → 브라우저에서 `/hello` 접속

### 실습 과제
- starter 프로젝트의 `TODO`를 채워 **`/bye`** 경로에서 작별 인사를 반환하는 메서드를 추가한다.
- 포트를 바꿔 실행해 본다: `application.yml`에 `server.port: 9090` (6차시 예고)

### 확인 질문
1. 라이브러리와 프레임워크의 차이는 "누가 ____을 제어하는가"이다. 빈칸은?
2. 톰캣을 따로 설치하지 않았는데 웹 서버가 뜬 이유는?

> 💡 **심화 — 내장 톰캣과 실행 가능한 JAR**
> `gradlew bootJar` 로 만든 JAR 파일 안에는 톰캣이 들어 있어 `java -jar hello.jar` 한 줄로 서버가 실행됩니다. 예전에는 WAR 파일을 만들어 외부 톰캣에 배포해야 했습니다. 6단계 Docker 배포가 쉬운 이유이기도 합니다.

---

## 2차시. 프로젝트 구조와 Gradle

### 학습 목표
- 스프링 부트 프로젝트의 폴더 구조와 각 파일의 역할을 설명할 수 있다.
- `build.gradle`에 의존성을 추가하고 새로고침할 수 있다.

### 설명 포인트
- **폴더 구조 지도**
  ```
  hello/
  ├─ build.gradle              # 프로젝트 설계도: 자바 버전, 의존성
  ├─ settings.gradle           # 프로젝트 이름
  ├─ gradlew, gradlew.bat      # Gradle을 설치하지 않아도 빌드하게 해 주는 래퍼
  └─ src/
     ├─ main/java/com/fastcamp/hello/
     │   └─ HelloApplication.java   # 시작점(main)
     ├─ main/resources/
     │   └─ application.yml         # 설정 파일 (기본은 .properties → .yml로 변경)
     └─ test/java/...               # 테스트 코드 (5단계)
  ```
- **비유: `build.gradle`은 장보기 목록.** "스프링 웹 1개, 롬복 1개" 라고 적으면 Gradle이 인터넷(Maven Central)에서 사 온다.
- **starter 의존성:** 관련 라이브러리 묶음. 웹 starter 하나로 톰캣·스프링 MVC·JSON 변환이 한꺼번에 들어온다. (Boot 4에서는 `spring-boot-starter-webmvc`, Boot 3 자료에서는 `spring-boot-starter-web`으로 표기)
- **`@SpringBootApplication` = 3가지 기능의 합체**
  - `@SpringBootConfiguration`: 이 클래스가 설정 클래스다
  - `@EnableAutoConfiguration`: 의존성을 보고 필요한 설정을 자동으로 해 준다
  - `@ComponentScan`: **이 클래스가 있는 패키지와 하위 패키지**에서 부품(빈)을 찾는다
- ⚠️ 흔한 실수: `HelloApplication`보다 **바깥 패키지**에 클래스를 만들면 스캔되지 않는다.

### 시연
1. `build.gradle` 읽기: `plugins`, `group`, `dependencies` 블록 설명
2. Boot 4 예제 공통 설정 확인 — JDK 21에서도 17 바이트코드로 빌드
   ```groovy
   tasks.withType(JavaCompile) {
       options.release = 17   // 자바 17 문법·바이트코드로 컴파일
   }
   ```
3. 터미널에서 `./gradlew build` → `build/libs/hello-0.0.1-SNAPSHOT.jar` 생성 → `java -jar`로 실행
4. 일부러 `com.example` 패키지에 컨트롤러를 만들어 404가 나는 것을 보여 주고, 원인 설명

### 실습 과제
- `application.properties`를 `application.yml`로 바꾸고 `spring.application.name`을 설정한다.
- `./gradlew build`로 JAR를 만들어 IntelliJ 없이 터미널에서 실행해 본다.

### 확인 질문
1. `@SpringBootApplication`이 하는 일 3가지는?
2. 새 컨트롤러를 만들었는데 404가 난다. 가장 먼저 확인할 것은?

> 💡 **심화 — 자동 설정은 어떻게 동작할까?**
> 스프링 부트는 클래스패스에 특정 클래스가 있는지(`@ConditionalOnClass`), 이미 등록한 빈이 있는지(`@ConditionalOnMissingBean`)를 보고 설정을 켜거나 끕니다. 실행 시 `--debug` 옵션을 주면 어떤 자동 설정이 적용됐는지 "CONDITIONS EVALUATION REPORT"로 확인할 수 있습니다.
>
> 💡 **Boot 4 주의사항** — Boot 4부터 자동 설정 모듈이 기술별로 잘게 나뉘었습니다. 인터넷의 Boot 3 예제에 나오는 starter 이름이나 패키지가 다를 수 있으니, 의존성은 Initializr에서 생성한 것을 기준으로 합니다.

---

## 3차시. Git/GitHub 기초

### 학습 목표
- 로컬 저장소를 만들고 커밋할 수 있다.
- GitHub에 저장소를 만들어 push하고, 브랜치·PR의 흐름을 설명할 수 있다.

### 설명 포인트
- **비유: Git은 게임 세이브 포인트.** 커밋 = 세이브, 브랜치 = 다른 루트로 플레이해 보기, 머지 = 좋은 루트를 본편에 합치기
- 세 영역: 작업 폴더 → (`git add`) → 스테이징 → (`git commit`) → 저장소 → (`git push`) → GitHub
- **`.gitignore`:** `build/`, `.idea/`, `.gradle/`처럼 올리면 안 되는 파일 목록. Initializr가 기본으로 만들어 준다.
- ⚠️ **비밀번호·토큰은 절대 커밋하지 않는다.** 한 번 push되면 지워도 기록에 남는다. (6차시 환경변수와 연결)
- 커밋 메시지 규칙(수업용): `feat: /bye 엔드포인트 추가`, `fix: 패키지 위치 수정`

### 시연
```bash
git init
git add .
git commit -m "feat: 첫 스프링 부트 프로젝트"
git branch -M main
git remote add origin https://github.com/<아이디>/spring-course.git
git push -u origin main

git switch -c feature/bye        # 새 브랜치에서 작업
# ... 코드 수정 ...
git commit -am "feat: /bye 엔드포인트 추가"
git push -u origin feature/bye   # GitHub에서 Pull Request 생성 → Merge
```
- IntelliJ의 Git 도구창(Commit, Push, Branches)으로 같은 작업을 다시 보여 준다.

### 실습 과제
- 1·2차시 프로젝트를 개인 GitHub 저장소 `spring-course`에 push한다.
- `feature/readme` 브랜치에서 README.md를 작성하고 PR을 만들어 직접 merge한다.
- **이후 매 단계 종료 시 커밋을 과제로 확인한다.**

### 확인 질문
1. `git add`와 `git commit`의 차이는?
2. `build/` 폴더를 커밋하지 않는 이유는?

> 💡 **심화 — 실수로 비밀값을 커밋했다면?**
> 마지막 커밋이면 `git commit --amend`로 고칠 수 있지만, 이미 push했다면 **비밀값 자체를 즉시 폐기·재발급**하는 것이 정답입니다. 기록을 지우는 것(`git filter-repo`)은 그다음 일입니다.

---

## 4차시. IoC와 DI

### 학습 목표
- 객체를 직접 `new` 할 때의 문제를 설명할 수 있다.
- 스프링 컨테이너가 객체를 만들어 주입하는 흐름(IoC/DI)을 설명하고, 생성자 주입으로 구현할 수 있다.

### 설명 포인트
- **비유: 커피머신과 원두.**
  - 커피머신이 원두를 *직접 만들어* 쓰면(`new ArabicaBean()`), 원두를 바꾸려면 머신을 뜯어고쳐야 한다.
  - 원두를 *밖에서 넣어 주면*(주입), 머신은 그대로 두고 원두만 바꿀 수 있다.
- **IoC(제어의 역전):** 객체 생성과 연결을 내가 아니라 **스프링 컨테이너**가 한다.
- **DI(의존성 주입):** 필요한 객체를 생성자 등으로 **밖에서 넣어 주는** 방법. IoC를 구현하는 수단.
- **빈(Bean):** 스프링 컨테이너가 관리하는 객체
- 주입 방법 3가지 중 **생성자 주입을 기본으로** 쓴다.
  | 방법 | 예 | 평가 |
  | :-- | :-- | :-- |
  | 생성자 주입 | `CoffeeMachine(CoffeeBean bean)` | ✅ 권장: `final` 가능, 누락 시 컴파일 에러, 테스트 쉬움 |
  | 필드 주입 | `@Autowired private CoffeeBean bean;` | ❌ 테스트에서 바꿔 끼우기 어려움 |
  | 세터 주입 | `setBean(...)` | 선택적 의존성에만 |

### 시연 (예제: `examples/stage1/02-di` — ①②는 `nospring/PlainJavaMain`, ③은 `DiApplication` 실행)
**① 스프링 없이 — 직접 new (문제 상황)**
```java
public class CoffeeMachine {
    private final ArabicaBean bean = new ArabicaBean(); // 원두가 고정됨
}
```

**② 인터페이스 + 생성자 주입 (스프링 없이 조립)**
```java
public interface CoffeeBean {
    String name();
}

public class ArabicaBean implements CoffeeBean {
    public String name() { return "아라비카"; }
}

public class CoffeeMachine {
    private final CoffeeBean bean;

    public CoffeeMachine(CoffeeBean bean) { // 밖에서 넣어 준다
        this.bean = bean;
    }

    public String brew() {
        return bean.name() + " 커피 완성!";
    }
}

// main에서 내가 직접 조립 → 이 '조립 담당'을 스프링이 대신해 준다
CoffeeMachine machine = new CoffeeMachine(new ArabicaBean());
```

**③ 스프링에게 조립 맡기기**
```java
@Component
public class ArabicaBean implements CoffeeBean { ... }

@Component
public class CoffeeMachine {
    private final CoffeeBean bean;

    public CoffeeMachine(CoffeeBean bean) { // 생성자가 하나면 @Autowired 생략 가능
        this.bean = bean;
    }
    ...
}

@SpringBootApplication
public class DiApplication {
    public static void main(String[] args) {
        SpringApplication.run(DiApplication.class, args);
    }

    @Bean // 앱 시작 직후 실행되는 코드
    CommandLineRunner run(CoffeeMachine machine) {
        return args -> System.out.println(machine.brew());
    }
}
```
- `ArabicaBean`의 `@Component`를 지우고 실행 → `No qualifying bean of type 'CoffeeBean'` 에러를 함께 읽는다.

### 실습 과제
- starter의 `TODO`: `RobustaBean`을 추가하고, `ArabicaBean`의 `@Component`를 옮겨 **CoffeeMachine 코드를 한 줄도 바꾸지 않고** 원두를 교체한다.
- 필드 주입 버전과 생성자 주입 버전을 비교해, 생성자 주입의 장점 2가지를 적는다.

### 확인 질문
1. IoC와 DI의 관계를 한 문장으로?
2. 생성자 주입을 권장하는 이유 2가지는?
3. `No qualifying bean of type` 에러가 나는 원인은?

> 💡 **심화 — 스프링 컨테이너의 정체**
> 컨테이너의 실체는 `ApplicationContext`입니다. `SpringApplication.run()`의 반환값이 바로 이것이며, `context.getBean(CoffeeMachine.class)`로 빈을 직접 꺼낼 수도 있습니다. 실무에서는 직접 꺼내지 않고 주입받는 것이 원칙입니다.

---

## 5차시. 빈 등록과 계층 구조

### 학습 목표
- Controller–Service–Repository 계층으로 빈을 나누어 등록하고 주입할 수 있다.
- 같은 타입의 빈이 여러 개일 때 `@Primary`/`@Qualifier`로 선택할 수 있다.
- 빈의 기본 스코프(싱글톤)와 생명주기 콜백을 설명할 수 있다.

### 설명 포인트
- **비유: 식당.** 홀 직원(Controller)은 주문을 받고, 주방장(Service)은 요리하고, 창고 관리인(Repository)은 재료를 꺼낸다. 각자 자기 일만 한다.
- 스테레오타입 애너테이션: 모두 `@Component`의 한 종류이며 **역할을 이름으로 드러낸다.**
  - `@Controller`/`@RestController`, `@Service`, `@Repository`
- 빈 등록 2가지 방법
  - **컴포넌트 스캔:** 내가 만든 클래스에 `@Component` 계열 붙이기
  - **`@Configuration` + `@Bean`:** 외부 라이브러리 객체처럼 내가 소스를 고칠 수 없는 경우
- 같은 타입이 2개면? → `NoUniqueBeanDefinitionException` → `@Primary`(기본값 지정) 또는 `@Qualifier("이름")`(콕 집어 선택)
- **싱글톤:** 빈은 기본적으로 앱 전체에서 **딱 하나**만 만들어져 공유된다.
  - ⚠️ 그래서 빈에 사용자별 데이터를 필드로 저장하면 안 된다(모든 사용자가 공유).
- **생명주기:** 생성 → 의존성 주입 → `@PostConstruct`(초기화) → 사용 → `@PreDestroy`(종료 직전)

### 시연 (예제: `examples/stage1/03-layered`)
```java
@Repository
public class MemberRepository {
    private final Map<Long, String> store = new HashMap<>();

    @PostConstruct // 빈 생성·주입이 끝난 직후 1번 실행
    void init() {
        store.put(1L, "홍길동");
        System.out.println("[Repository] 초기 데이터 준비 완료");
    }

    public String findName(Long id) { return store.get(id); }
}

@Service
public class MemberService {
    private final MemberRepository memberRepository;

    public MemberService(MemberRepository memberRepository) {
        this.memberRepository = memberRepository;
    }

    public String greet(Long id) {
        return memberRepository.findName(id) + "님, 환영합니다!";
    }
}

@RestController
public class MemberController {
    private final MemberService memberService;

    public MemberController(MemberService memberService) {
        this.memberService = memberService;
    }

    @GetMapping("/members/1/greet")
    public String greet() { return memberService.greet(1L); }
}
```
- `@Configuration` + `@Bean`으로 `Clock`(외부 클래스) 빈을 등록해 서비스에서 주입받는 것도 보여 준다.
- `DiscountPolicy` 구현체 2개(`FixDiscountPolicy`, `RateDiscountPolicy`)를 등록해 에러를 내고 `@Primary`/`@Qualifier`로 해결한다. → `GET /price`
- `GET /visits`를 브라우저 두 개로 번갈아 열어 싱글톤 빈의 필드가 공유되는 것을 보여 준다.

### 실습 과제
- starter의 `TODO`: 계층별 클래스에 알맞은 애너테이션을 붙이고 생성자 주입을 완성해 `/members/1/greet`가 동작하게 한다.
- `@PreDestroy` 메서드를 추가하고, 앱 종료 시 로그가 찍히는지 확인한다.

### 확인 질문
1. `@Service`와 `@Component`의 기능상 차이는?
2. `@Bean`으로 등록해야 하는 대표적인 경우는?
3. 싱글톤 빈에 `private int count;` 필드를 두고 요청마다 증가시키면 어떤 문제가 생길까?

> 💡 **심화 — 스코프 종류**
> `singleton`(기본), `prototype`(요청할 때마다 새로 생성, `@PreDestroy` 호출 안 됨), 웹 스코프(`request`, `session`)가 있습니다. 실무 백엔드 코드의 대부분은 싱글톤이며, 그래서 서비스·리포지토리는 **상태 없이(stateless)** 설계합니다.

---

## 6차시. 설정과 프로필

### 학습 목표
- `application.yml`에 설정값을 정의하고 코드에서 읽을 수 있다.
- `dev`/`prod` 프로필로 환경별 설정을 분리하고, 비밀값을 환경변수로 주입할 수 있다.

### 설명 포인트
- **비유: 같은 앱, 다른 옷.** 개발할 때는 편한 옷(로컬 DB, 자세한 로그), 운영할 때는 정장(운영 DB, 최소 로그). 코드는 그대로, 설정만 갈아입는다.
- YAML 문법: 들여쓰기(공백 2칸)로 계층 표현, 탭 사용 금지
- 값 읽기 2가지
  - `@Value("${app.name}")`: 값 하나를 간단히
  - **`@ConfigurationProperties(prefix = "app")`**: 관련 값 묶음을 객체로 (권장)
- 프로필 파일: `application.yml`(공통) + `application-dev.yml` + `application-prod.yml`
- 활성화: `spring.profiles.active: dev` 또는 실행 시 `--spring.profiles.active=prod`
- **환경변수:** `${JWT_SECRET:local-dev-secret}` → 환경변수가 있으면 그 값, 없으면 기본값

### 시연 (예제: `examples/stage1/04-config`)
```yaml
# application.yml (공통)
spring:
  application:
    name: config-demo
  profiles:
    active: dev
app:
  name: 패스트 게시판
  max-upload-count: 5
  secret: ${APP_SECRET:local-dev-secret}   # 운영에서는 환경변수로 주입
```
```yaml
# application-dev.yml
server:
  port: 8080
app:
  welcome-message: "[개발] 테스트 서버입니다"
```
```yaml
# application-prod.yml
server:
  port: 8081   # 실습 PC에서 80 포트는 관리자 권한이 필요해 8081 사용
app:
  welcome-message: "환영합니다"
```
```java
@ConfigurationProperties(prefix = "app")
public record AppProperties(
        String name,
        int maxUploadCount,      // yml의 max-upload-count 와 자동 연결
        String secret,
        String welcomeMessage) {
}

@SpringBootApplication
@ConfigurationPropertiesScan // @ConfigurationProperties 클래스를 찾아 빈으로 등록
public class ConfigApplication { ... }
```
- IntelliJ Run Configuration에서 Active profiles를 `prod`로 바꿔 실행 → http://localhost:8081/info 에서 포트·메시지 변화 확인
- 환경변수 `APP_SECRET`을 설정해 실행 → 값이 바뀌는 것 확인 (비밀값은 로그에 앞 4자리만 출력)

### 실습 과제
- starter의 `TODO`: `AppProperties`에 `adminEmail` 항목을 추가하고 프로필별로 다른 값을 넣는다.
- `GET /info`에서 현재 프로필 이름과 `welcomeMessage`를 반환한다. (힌트: `Environment#getActiveProfiles()`)

### 확인 질문
1. `@Value`보다 `@ConfigurationProperties`가 나은 점은?
2. `${APP_SECRET:local-dev-secret}`에서 `:` 뒤의 값은 언제 쓰일까?
3. DB 비밀번호를 `application-prod.yml`에 그대로 적어 GitHub에 올리면 안 되는 이유는?

> 💡 **심화 — 설정값 우선순위**
> 같은 키가 여러 곳에 있으면 대략 **명령줄 인자 > 환경변수 > 프로필별 yml > 공통 yml** 순으로 이깁니다. 그래서 Docker·클라우드에서는 yml을 고치지 않고 환경변수만 바꿔 같은 이미지를 여러 환경에 배포합니다(6단계).

---

## 7차시. Lombok, 로깅, 단계 정리

### 학습 목표
- Lombok으로 반복 코드를 줄이되, 주의해야 할 애너테이션을 구분할 수 있다.
- `System.out.println` 대신 SLF4J 로거로 레벨별 로그를 남길 수 있다.
- 1단계 내용을 종합 과제로 정리한다.

### 설명 포인트
- **Lombok:** 컴파일할 때 getter·생성자 등을 자동으로 만들어 주는 도구
  | 애너테이션 | 생성하는 것 | 수업 기준 |
  | :-- | :-- | :-- |
  | `@Getter` | getter | ✅ 자주 사용 |
  | `@RequiredArgsConstructor` | `final` 필드 생성자 | ✅ 생성자 주입과 짝꿍 |
  | `@Builder` | 빌더 패턴 | ✅ DTO·엔티티 생성 |
  | `@ToString` | toString | 연관관계 필드는 제외 |
  | `@Setter`, `@Data` | setter 등 전부 | ⚠️ 엔티티에는 지양 (3단계에서 이유 설명) |
- IntelliJ 설정: Settings → Build → Compiler → Annotation Processors → **Enable annotation processing**
- **왜 println 대신 로거?** 레벨 조절(운영에선 끄기), 시간·스레드 정보 자동 출력, 파일 저장 가능
- 로그 레벨: `TRACE < DEBUG < INFO < WARN < ERROR` — 설정한 레벨 **이상만** 출력
- 스프링 부트 기본 로깅: **SLF4J(인터페이스) + Logback(구현체)**

### 시연 (예제: `examples/stage1/05-lombok-logging` — 아래는 핵심만 줄인 코드, 예제는 수량·가게 이름 포함)
**Before**
```java
@Service
public class OrderService {
    private final OrderRepository orderRepository;

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public void order(String item) {
        System.out.println("주문: " + item);
    }
}
```
**After**
```java
@Slf4j                    // log 변수를 자동 생성
@Service
@RequiredArgsConstructor  // final 필드 생성자를 자동 생성 → 생성자 주입
public class OrderService {
    private final OrderRepository orderRepository;

    public void order(String item) {
        log.debug("주문 요청 상세: item={}", item); // {} 자리에 값이 들어간다
        log.info("주문 완료: {}", item);
        if (item.isBlank()) {
            log.warn("빈 상품명으로 주문 시도");
        }
    }
}
```
```yaml
# application-dev.yml
logging:
  level:
    com.fastcamp: debug   # 내 코드는 debug까지
    root: info
```
- prod 프로필에서는 `com.fastcamp: info` → debug 로그가 사라지는 것 확인
- `"주문: " + item` 문자열 결합 대신 `{}` 플레이스홀더를 쓰는 이유 설명

### 실습 과제 — 1단계 종합
starter `examples/stage1/05-lombok-logging`의 `TODO`를 완성한다.
1. `Controller → Service → Repository` 3계층 구조, **Lombok 생성자 주입**
2. `AppProperties`로 `app.shop-name`을 읽어 응답에 포함
3. `dev`에서는 DEBUG 로그, `prod`에서는 INFO 로그만 출력
4. 완성 후 GitHub에 `stage1` 브랜치로 push하고 PR 생성

### 확인 질문
1. `@RequiredArgsConstructor`가 생성자 주입과 잘 어울리는 이유는?
2. 로그 레벨을 `info`로 설정하면 `log.debug()`는 출력될까?
3. 엔티티에 `@Data`를 붙이면 안 되는 이유를 하나 추측해 보자. (3단계 예고)

> 💡 **심화 — 로그를 파일로 남기기**
> `logging.file.name: logs/app.log`만 추가해도 파일로 저장됩니다. 날짜별 분할·보관 기간 설정 등 세밀한 제어는 `src/main/resources/logback-spring.xml`로 하며, `<springProfile name="prod">`로 프로필별 설정도 가능합니다.

---

## 1단계 마무리 체크리스트

- [ ] Spring Initializr로 프로젝트를 만들고 실행할 수 있다
- [ ] `build.gradle`과 프로젝트 구조를 설명할 수 있다
- [ ] Git으로 커밋·브랜치·push·PR을 할 수 있다
- [ ] IoC/DI 개념과 생성자 주입의 장점을 설명할 수 있다
- [ ] 계층별 빈을 등록하고, 같은 타입 빈 충돌을 해결할 수 있다
- [ ] `application.yml`, 프로필, 환경변수로 설정을 분리할 수 있다
- [ ] Lombok과 SLF4J 로거를 사용할 수 있다

**다음 단계 예고:** 2단계에서는 오늘 맛본 `@RestController`로 회원·게시글 CRUD REST API를 본격적으로 만듭니다.
