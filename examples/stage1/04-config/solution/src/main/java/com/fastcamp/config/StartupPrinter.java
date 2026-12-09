package com.fastcamp.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/** 앱 시작 시 읽어 온 설정값을 콘솔에 출력한다. 비밀값은 앞 4자리만 보여 준다. */
@Component
public class StartupPrinter implements CommandLineRunner {

    private final AppProperties props;

    public StartupPrinter(AppProperties props) {
        this.props = props;
    }

    @Override
    public void run(String... args) {
        System.out.println("=== 설정값 확인 ===");
        System.out.println("app.name             = " + props.name());
        System.out.println("app.max-upload-count = " + props.maxUploadCount());
        System.out.println("app.secret           = " + mask(props.secret()));
        System.out.println("app.welcome-message  = " + props.welcomeMessage());
    }

    // 비밀값은 로그에 그대로 찍지 않는다
    static String mask(String secret) {
        if (secret == null || secret.length() <= 4) {
            return "****";
        }
        return secret.substring(0, 4) + "****";
    }
}
