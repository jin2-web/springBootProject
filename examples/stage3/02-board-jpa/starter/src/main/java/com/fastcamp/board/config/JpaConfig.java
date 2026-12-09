package com.fastcamp.board.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * [3단계 7차시] Auditing 활성화.
 * 메인 클래스가 아닌 별도 설정 클래스에 두어 @WebMvcTest 같은 슬라이스 테스트에 영향을 주지 않게 한다.
 */
@Configuration
@EnableJpaAuditing
public class JpaConfig {
}
