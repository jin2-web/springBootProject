package com.fastcamp.jpabasics.account;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/** [3단계 4차시] 트랜잭션 시연 */
@Slf4j
@Service
@Transactional(readOnly = true) // 기본은 읽기 전용, 쓰기 메서드에만 @Transactional
@RequiredArgsConstructor
public class TransferService {

    public static final long TRANSFER_LIMIT = 70_000;

    private final AccountRepository accountRepository;

    /** 출금 → 한도 검사 → 입금. 중간에 예외가 나면 앞의 출금도 함께 취소되어야 한다. */
    @Transactional // 쓰기 작업: 모두 성공하면 commit, RuntimeException 이 나면 rollback
    public void transfer(Long fromId, Long toId, long amount) {
        log.info("transfer() 트랜잭션 활성화 여부 = {}", TransactionSynchronizationManager.isActualTransactionActive());
        Account from = accountRepository.findById(fromId).orElseThrow();
        Account to = accountRepository.findById(toId).orElseThrow();

        from.withdraw(amount);  // 잔액 부족이면 IllegalStateException
        validateLimit(amount);  // 한도 초과면 IllegalArgumentException → 출금도 롤백
        to.deposit(amount);
        // save() 를 부르지 않아도 commit 시 변경 감지로 UPDATE 된다
    }

    /**
     * [시연] 트랜잭션 없이 실행하면? 각 save() 가 즉시 커밋되어,
     * 출금 후 한도 초과 예외가 나면 출금만 반영되고 입금은 안 된다 → 돈이 사라진다.
     */
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public void transferWithoutTransaction(Long fromId, Long toId, long amount) {
        Account from = accountRepository.findById(fromId).orElseThrow();
        Account to = accountRepository.findById(toId).orElseThrow();

        from.withdraw(amount);
        accountRepository.save(from); // 트랜잭션이 없으니 바로 DB 에 반영
        validateLimit(amount);
        to.deposit(amount);
        accountRepository.save(to);
    }

    /**
     * [시연] 내부 호출(self-invocation) 함정.
     * this.transfer() 는 프록시를 거치지 않으므로 transfer() 의 @Transactional 이 무시된다.
     * → 조회한 엔티티가 바로 준영속이 되어 변경 감지가 동작하지 않고, 이체가 반영되지 않는다.
     */
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public void transferBySelfInvocation(Long fromId, Long toId, long amount) {
        this.transfer(fromId, toId, amount);
    }

    private void validateLimit(long amount) {
        if (amount > TRANSFER_LIMIT) {
            throw new IllegalArgumentException("1회 이체 한도(" + TRANSFER_LIMIT + "원)를 초과했습니다.");
        }
    }
}
