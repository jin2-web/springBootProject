package com.fastcamp.jpabasics.account;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** [3단계 4차시] 트랜잭션 시연용 계좌 */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 20)
    private String owner;

    @Column(nullable = false)
    private long balance;

    public Account(String owner, long balance) {
        this.owner = owner;
        this.balance = balance;
    }

    public void withdraw(long amount) {
        if (balance < amount) {
            throw new IllegalStateException(owner + " 계좌 잔액이 부족합니다.");
        }
        balance -= amount;
    }

    public void deposit(long amount) {
        balance += amount;
    }
}
