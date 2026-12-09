package com.fastcamp.config;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.core.env.Environment;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class InfoController {

    private final AppProperties props;
    private final Environment environment; // 현재 활성 프로필 등 실행 환경 정보

    public InfoController(AppProperties props, Environment environment) {
        this.props = props;
        this.environment = environment;
    }

    // dev:  http://localhost:8080/info
    // prod: http://localhost:8081/info
    @GetMapping("/info")
    public Map<String, Object> info() {
        Map<String, Object> result = new LinkedHashMap<>(); // Map 을 반환하면 JSON 으로 변환된다
        result.put("profiles", Arrays.asList(environment.getActiveProfiles()));
        result.put("name", props.name());
        result.put("welcomeMessage", props.welcomeMessage());
        result.put("adminEmail", props.adminEmail());
        result.put("maxUploadCount", props.maxUploadCount());
        return result;
    }
}
