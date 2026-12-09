package com.fastcamp.jpabasics.account;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/** 시작할 때 계좌 2개를 만든다: 1번 김철수 100,000원 / 2번 이영희 50,000원 */
@Component
@RequiredArgsConstructor
public class AccountInitializer implements ApplicationRunner {

    private final AccountRepository accountRepository;

    @Override
    public void run(org.springframework.boot.ApplicationArguments args) {
        if (accountRepository.count() == 0) {
            accountRepository.save(new Account("김철수", 100_000));
            accountRepository.save(new Account("이영희", 50_000));
        }
    }
}
