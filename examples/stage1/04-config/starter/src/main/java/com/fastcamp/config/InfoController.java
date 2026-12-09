package com.fastcamp.config;

import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class InfoController {

    private final AppProperties props;

    public InfoController(AppProperties props) {
        this.props = props;
    }

    // dev:  http://localhost:8080/info
    // prod: http://localhost:8081/info
    @GetMapping("/info")
    public Map<String, Object> info() {
        Map<String, Object> result = new LinkedHashMap<>(); // Map 을 반환하면 JSON 으로 변환된다
        result.put("name", props.name());

        // TODO 2: 아래 값들도 응답에 추가하세요.
        //   - "profiles": 현재 활성 프로필 목록
        //       힌트: org.springframework.core.env.Environment 를 생성자로 주입받아 getActiveProfiles()
        //   - "welcomeMessage", "adminEmail"
        // TODO 3: IntelliJ Run Configuration 의 Active profiles 를 prod 로 바꿔 실행하고
        //         http://localhost:8081/info 결과가 어떻게 달라지는지 확인하세요.
        return result;
    }
}
