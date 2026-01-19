package com.example.accounts.infrastructure.persistence.repository;

import com.example.accounts.domain.entity.Account;
import com.example.accounts.infrastructure.persistence.entity.AccountEntity;
import com.example.accounts.infrastructure.persistence.jpa.AccountJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class AccountRepositoryImpl {

    private final AccountJpaRepository jpaRepository;

    public Mono<Account> save(Account account) {
        AccountEntity entity = toEntity(account);
        return jpaRepository.save(entity).map(this::toDomain);
    }

    public Mono<Account> findById(Long id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    public Flux<Account> findAll() {
        return jpaRepository.findAll().map(this::toDomain);
    }

    public Mono<Account> findByAccountNumber(String accountNumber) {
        return jpaRepository.findByAccountNumber(accountNumber).map(this::toDomain);
    }

    public Flux<Account> findByCustomerId(Long customerId) {
        return jpaRepository.findByCustomerId(customerId).map(this::toDomain);
    }

    public Mono<Void> deleteById(Long id) {
        return jpaRepository.deleteById(id);
    }

    private AccountEntity toEntity(Account account) {
        return AccountEntity.builder()
                .id(account.getId())
                .accountNumber(account.getAccountNumber())
                .accountType(account.getAccountType())
                .initialBalance(account.getInitialBalance())
                .currentBalance(account.getCurrentBalance())
                .status(account.getStatus())
                .customerId(account.getCustomerId())
                .build();
    }

    private Account toDomain(AccountEntity entity) {
        return Account.builder()
                .id(entity.getId())
                .accountNumber(entity.getAccountNumber())
                .accountType(entity.getAccountType())
                .initialBalance(entity.getInitialBalance())
                .currentBalance(entity.getCurrentBalance())
                .status(entity.getStatus())
                .customerId(entity.getCustomerId())
                .build();
    }
}



