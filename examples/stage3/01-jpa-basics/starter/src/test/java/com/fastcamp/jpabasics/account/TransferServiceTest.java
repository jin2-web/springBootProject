package com.fastcamp.jpabasics.account;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * [3단계 4차시] 트랜잭션 테스트.
 * 테스트 메서드에 @Transactional 을 붙이지 않았다 → 서비스의 트랜잭션이 실제로 commit/rollback 되는지 확인하기 위해.
 */
@Disabled("TODO [4차시] 완료 후 이 줄을 지우고 실행하세요")
@SpringBootTest
class TransferServiceTest {

    @Autowired
    TransferService transferService;

    @Autowired
    AccountRepository accountRepository;

    Long kimId;
    Long leeId;

    @BeforeEach
    void setUp() {
        accountRepository.deleteAll();
        kimId = accountRepository.save(new Account("김철수", 100_000)).getId();
        leeId = accountRepository.save(new Account("이영희", 50_000)).getId();
    }

    @Test
    void 정상_이체() {
        transferService.transfer(kimId, leeId, 30_000);

        assertThat(balance(kimId)).isEqualTo(70_000);
        assertThat(balance(leeId)).isEqualTo(80_000);
    }

    @Test
    void 한도를_초과하면_이미_출금한_금액도_롤백된다() {
        assertThatThrownBy(() -> transferService.transfer(kimId, leeId, 80_000))
                .isInstanceOf(IllegalArgumentException.class);

        assertThat(balance(kimId)).isEqualTo(100_000);
        assertThat(balance(leeId)).isEqualTo(50_000);
    }

    @Test
    void 잔액이_부족하면_아무것도_바뀌지_않는다() {
        assertThatThrownBy(() -> transferService.transfer(leeId, kimId, 60_000))
                .isInstanceOf(IllegalStateException.class);

        assertThat(balance(kimId)).isEqualTo(100_000);
        assertThat(balance(leeId)).isEqualTo(50_000);
    }

    @Test
    void 트랜잭션이_없으면_출금만_반영되고_돈이_사라진다() {
        assertThatThrownBy(() -> transferService.transferWithoutTransaction(kimId, leeId, 80_000))
                .isInstanceOf(IllegalArgumentException.class);

        assertThat(balance(kimId)).isEqualTo(20_000); // 출금은 반영됨
        assertThat(balance(leeId)).isEqualTo(50_000); // 입금은 안 됨
    }

    @Test
    void 내부_호출이면_Transactional이_무시되어_이체가_반영되지_않는다() {
        transferService.transferBySelfInvocation(kimId, leeId, 30_000); // 예외 없이 끝나지만

        assertThat(balance(kimId)).isEqualTo(100_000);                  // 잔액은 그대로
        assertThat(balance(leeId)).isEqualTo(50_000);
    }

    private long balance(Long id) {
        return accountRepository.findById(id).orElseThrow().getBalance();
    }
}
