package com.fastcamp.layered.config;

import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 내가 소스를 고칠 수 없는 외부 클래스는 @Component 를 붙일 수 없다.
 * → @Configuration 클래스 안에서 @Bean 메서드로 직접 만들어 등록한다.
 */
@Configuration
public class AppConfig {

    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }
}
