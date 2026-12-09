package com.fastcamp.di;

import com.fastcamp.di.coffee.CoffeeMachine;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class DiApplication {

    public static void main(String[] args) {
        SpringApplication.run(DiApplication.class, args);
    }

    // 앱이 시작된 직후 1번 실행되는 코드.
    // 매개변수 CoffeeMachine 도 스프링이 찾아서 넣어 준다(주입).
    @Bean
    CommandLineRunner run(CoffeeMachine machine) {
        return args -> System.out.println("☕ " + machine.brew());
    }
}
