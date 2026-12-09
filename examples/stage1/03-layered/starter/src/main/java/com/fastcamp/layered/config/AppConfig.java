package com.fastcamp.layered.config;

import org.springframework.context.annotation.Configuration;

/**
 * 외부 클래스(내가 소스를 고칠 수 없는 클래스)를 빈으로 등록하는 곳.
 */
@Configuration
public class AppConfig {

    // TODO 5 (도전): java.time.Clock 을 반환하는 @Bean 메서드를 추가하세요.
    //   return Clock.systemDefaultZone();
}
