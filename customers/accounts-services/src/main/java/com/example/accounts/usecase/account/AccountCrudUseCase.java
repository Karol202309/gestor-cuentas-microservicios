package com.example.accounts.usecase.account;

import com.example.accounts.domain.entity.Account;
import com.example.accounts.domain.entity.Movement;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface AccountCrudUseCase {

    Mono<Account> createAccount(Account account);

    Mono<Account> getAccountById(Long id);

    Flux<Account> getAllAccounts();

    Flux<Account> getAccountsByCustomerId(Long customerId);

    Mono<Account> updateAccount(Long id, Account account);

    Mono<Void> deleteAccount(Long id);

    Mono<Movement> createMovement(Movement movement);

    Flux<Movement> getMovementsByAccountId(Long accountId);

    Flux<Movement> getMovementsByDateRange(Long accountId, LocalDateTime startDate, LocalDateTime endDate);
}



