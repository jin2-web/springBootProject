package com.fastcamp.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * application.yml 의 app.* 값을 한 객체로 묶어 읽는다.
 * yml 의 케밥 표기(max-upload-count)가 자바의 카멜 표기(maxUploadCount)와 자동으로 연결된다.
 */
@ConfigurationProperties(prefix = "app")
public record AppProperties(
        String name,
        int maxUploadCount,
        String secret,
        String welcomeMessage
        // TODO 1-1: 관리자 이메일(adminEmail) 항목을 추가하세요.
) {
}
