package com.example.accounts.usecase.account;

import com.example.accounts.domain.entity.Account;
import com.example.accounts.domain.entity.Movement;
import com.example.accounts.domain.exception.BusinessException;
import com.example.accounts.domain.exception.NotFoundException;
import com.example.accounts.infrastructure.persistence.repository.AccountRepositoryImpl;
import com.example.accounts.infrastructure.persistence.repository.MovementRepositoryImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class AccountCrudService implements AccountCrudUseCase {

    private final AccountRepositoryImpl accountRepository;
    private final MovementRepositoryImpl movementRepository;

    @Override
    public Mono<Account> createAccount(Account account) {
        log.info("Creating account: {}", account.getAccountNumber());
        account.setCurrentBalance(account.getInitialBalance());
        return accountRepository.save(account)
                .doOnSuccess(a -> log.info("Account created with id: {}", a.getId()));
    }

    @Override
    public Mono<Account> getAccountById(Long id) {
        log.info("Getting account by id: {}", id);
        return accountRepository.findById(id)
                .switchIfEmpty(Mono.error(new NotFoundException("Account not found with id: " + id)));
    }

    @Override
    public Flux<Account> getAllAccounts() {
        log.info("Getting all accounts");
        return accountRepository.findAll();
    }

    @Override
    public Flux<Account> getAccountsByCustomerId(Long customerId) {
        log.info("Getting accounts for customer: {}", customerId);
        return accountRepository.findByCustomerId(customerId);
    }

    @Override
    public Mono<Account> updateAccount(Long id, Account account) {
        log.info("Updating account: {}", id);
        return accountRepository.findById(id)
                .switchIfEmpty(Mono.error(new NotFoundException("Account not found with id: " + id)))
                .flatMap(existing -> {
                    existing.setAccountNumber(account.getAccountNumber());
                    existing.setAccountType(account.getAccountType());
                    existing.setStatus(account.getStatus());
                    return accountRepository.save(existing);
                })
                .doOnSuccess(a -> log.info("Account updated: {}", a.getId()));
    }

    @Override
    public Mono<Void> deleteAccount(Long id) {
        log.info("Deleting account: {}", id);
        return accountRepository.findById(id)
                .switchIfEmpty(Mono.error(new NotFoundException("Account not found with id: " + id)))
                .flatMap(account -> accountRepository.deleteById(id))
                .doOnSuccess(v -> log.info("Account deleted: {}", id));
    }

    @Override
    public Mono<Movement> createMovement(Movement movement) {
        log.info("Creating movement for account: {}", movement.getAccountId());

        // Validate amount
        if (movement.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            return Mono.error(new BusinessException("Amount must be greater than zero"));
        }

        return accountRepository.findById(movement.getAccountId())
                .switchIfEmpty(Mono.error(new NotFoundException("Account not found")))
                .flatMap(account -> {
                    BigDecimal newBalance;

                    // Calculate new balance
                    if ("DEBIT".equals(movement.getMovementType())) {
                        newBalance = account.getCurrentBalance().subtract(movement.getAmount());
                        if (newBalance.compareTo(BigDecimal.ZERO) < 0) {
                            return Mono.error(new BusinessException("Saldo no disponible"));
                        }
                    } else {
                        newBalance = account.getCurrentBalance().add(movement.getAmount());
                    }

                    movement.setMovementDate(LocalDateTime.now());
                    movement.setBalance(newBalance);

                    // Save movement and update account
                    return movementRepository.save(movement)
                            .flatMap(savedMovement -> {
                                account.setCurrentBalance(newBalance);
                                return accountRepository.save(account)
                                        .thenReturn(savedMovement);
                            });
                })
                .doOnSuccess(m -> log.info("Movement created with id: {}", m.getId()));
    }

    @Override
    public Flux<Movement> getMovementsByAccountId(Long accountId) {
        log.info("Getting movements for account: {}", accountId);
        return movementRepository.findByAccountId(accountId);
    }

    @Override
    public Flux<Movement> getMovementsByDateRange(Long accountId, LocalDateTime startDate, LocalDateTime endDate) {
        log.info("Getting movements for account {} between {} and {}", accountId, startDate, endDate);
        return movementRepository.findByAccountIdAndDateRange(accountId, startDate, endDate);
    }
}

