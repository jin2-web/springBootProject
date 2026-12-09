package com.fastcamp.jpabasics.account;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * [3단계 4차시] 트랜잭션 시연용 API. 매 요청 후 GET /demo/accounts 로 잔액을 확인한다.
 *   GET  /demo/accounts
 *   POST /demo/transfer?from=1&to=2&amount=30000            정상 이체
 *   POST /demo/transfer?from=1&to=2&amount=80000            한도 초과 → 전부 롤백
 *   POST /demo/transfer-no-tx?from=1&to=2&amount=80000      트랜잭션 없음 → 출금만 반영 (돈이 사라짐)
 *   POST /demo/transfer-self-call?from=1&to=2&amount=30000  내부 호출 → @Transactional 무시
 */
@RestController
@RequestMapping("/demo")
@RequiredArgsConstructor
public class AccountController {

    private final AccountRepository accountRepository;
    private final TransferService transferService;

    public record AccountView(Long id, String owner, long balance) {
        static AccountView from(Account a) {
            return new AccountView(a.getId(), a.getOwner(), a.getBalance());
        }
    }

    @GetMapping("/accounts")
    public List<AccountView> accounts() {
        return accountRepository.findAll().stream().map(AccountView::from).toList();
    }

    @PostMapping("/transfer")
    public List<AccountView> transfer(@RequestParam Long from, @RequestParam Long to, @RequestParam long amount) {
        transferService.transfer(from, to, amount);
        return accounts();
    }

    @PostMapping("/transfer-no-tx")
    public List<AccountView> transferNoTx(@RequestParam Long from, @RequestParam Long to, @RequestParam long amount) {
        transferService.transferWithoutTransaction(from, to, amount);
        return accounts();
    }

    @PostMapping("/transfer-self-call")
    public List<AccountView> transferSelfCall(@RequestParam Long from, @RequestParam Long to, @RequestParam long amount) {
        transferService.transferBySelfInvocation(from, to, amount);
        return accounts();
    }

    @ExceptionHandler({IllegalStateException.class, IllegalArgumentException.class, NoSuchElementException.class})
    public ResponseEntity<Map<String, Object>> fail(RuntimeException e) {
        return ResponseEntity.badRequest().body(Map.of("error", e.getMessage(), "accounts", accounts()));
    }
}
