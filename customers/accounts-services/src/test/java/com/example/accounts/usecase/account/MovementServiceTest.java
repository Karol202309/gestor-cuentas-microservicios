package com.example.accounts.usecase.account;

import com.example.accounts.domain.entity.Account;
import com.example.accounts.domain.entity.Movement;
import com.example.accounts.domain.exception.BusinessException;
import com.example.accounts.domain.exception.NotFoundException;
import com.example.accounts.infrastructure.persistence.repository.AccountRepositoryImpl;
import com.example.accounts.infrastructure.persistence.repository.MovementRepositoryImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Movement Service Unit Tests")
class MovementServiceTest {

    @Mock
    private AccountRepositoryImpl accountRepository;

    @Mock
    private MovementRepositoryImpl movementRepository;

    @InjectMocks
    private AccountCrudService accountCrudService;

    private Account testAccount;
    private Movement testMovement;

    @BeforeEach
    void setUp() {
        testAccount = Account.builder()
                .id(1L)
                .accountNumber("478758")
                .accountType("SAVINGS")
                .initialBalance(BigDecimal.valueOf(2000))
                .currentBalance(BigDecimal.valueOf(2000))
                .status(true)
                .customerId(1L)
                .build();

        testMovement = Movement.builder()
                .id(1L)
                .movementType("DEBIT")
                .amount(BigDecimal.valueOf(575))
                .accountId(1L)
                .build();
    }

    @Test
    @DisplayName("Should create debit movement successfully when sufficient balance")
    void createDebitMovement_WithSufficientBalance_Success() {
        // Arrange
        Movement debitMovement = Movement.builder()
                .movementType("DEBIT")
                .amount(BigDecimal.valueOf(575))
                .accountId(1L)
                .build();

        Movement savedMovement = Movement.builder()
                .id(1L)
                .movementDate(LocalDateTime.now())
                .movementType("DEBIT")
                .amount(BigDecimal.valueOf(575))
                .balance(BigDecimal.valueOf(1425))
                .accountId(1L)
                .build();

        when(accountRepository.findById(1L)).thenReturn(Mono.just(testAccount));
        when(movementRepository.save(any(Movement.class))).thenReturn(Mono.just(savedMovement));
        when(accountRepository.save(any(Account.class))).thenReturn(Mono.just(testAccount));

        // Act & Assert
        StepVerifier.create(accountCrudService.createMovement(debitMovement))
                .expectNextMatches(movement ->
                    movement.getBalance().compareTo(BigDecimal.valueOf(1425)) == 0 &&
                    movement.getMovementType().equals("DEBIT")
                )
                .verifyComplete();

        verify(accountRepository, times(1)).findById(1L);
        verify(movementRepository, times(1)).save(any(Movement.class));
        verify(accountRepository, times(1)).save(any(Account.class));
    }

    @Test
    @DisplayName("Should fail to create debit movement when insufficient balance")
    void createDebitMovement_WithInsufficientBalance_ShouldFail() {
        // Arrange
        Movement largeDebitMovement = Movement.builder()
                .movementType("DEBIT")
                .amount(BigDecimal.valueOf(5000))
                .accountId(1L)
                .build();

        when(accountRepository.findById(1L)).thenReturn(Mono.just(testAccount));

        // Act & Assert
        StepVerifier.create(accountCrudService.createMovement(largeDebitMovement))
                .expectErrorMatches(throwable ->
                    throwable instanceof BusinessException &&
                    throwable.getMessage().equals("Saldo no disponible")
                )
                .verify();

        verify(accountRepository, times(1)).findById(1L);
        verify(movementRepository, never()).save(any(Movement.class));
        verify(accountRepository, never()).save(any(Account.class));
    }

    @Test
    @DisplayName("Should create credit movement successfully")
    void createCreditMovement_Success() {
        // Arrange
        Movement creditMovement = Movement.builder()
                .movementType("CREDIT")
                .amount(BigDecimal.valueOf(600))
                .accountId(1L)
                .build();

        Movement savedMovement = Movement.builder()
                .id(2L)
                .movementDate(LocalDateTime.now())
                .movementType("CREDIT")
                .amount(BigDecimal.valueOf(600))
                .balance(BigDecimal.valueOf(2600))
                .accountId(1L)
                .build();

        when(accountRepository.findById(1L)).thenReturn(Mono.just(testAccount));
        when(movementRepository.save(any(Movement.class))).thenReturn(Mono.just(savedMovement));
        when(accountRepository.save(any(Account.class))).thenReturn(Mono.just(testAccount));

        // Act & Assert
        StepVerifier.create(accountCrudService.createMovement(creditMovement))
                .expectNextMatches(movement ->
                    movement.getBalance().compareTo(BigDecimal.valueOf(2600)) == 0 &&
                    movement.getMovementType().equals("CREDIT")
                )
                .verifyComplete();

        verify(accountRepository, times(1)).findById(1L);
        verify(movementRepository, times(1)).save(any(Movement.class));
    }

    @Test
    @DisplayName("Should fail to create movement with zero amount")
    void createMovement_WithZeroAmount_ShouldFail() {
        // Arrange
        Movement zeroAmountMovement = Movement.builder()
                .movementType("DEBIT")
                .amount(BigDecimal.ZERO)
                .accountId(1L)
                .build();

        // Act & Assert
        StepVerifier.create(accountCrudService.createMovement(zeroAmountMovement))
                .expectErrorMatches(throwable ->
                    throwable instanceof BusinessException &&
                    throwable.getMessage().equals("Amount must be greater than zero")
                )
                .verify();

        verify(accountRepository, never()).findById(anyLong());
        verify(movementRepository, never()).save(any(Movement.class));
    }

    @Test
    @DisplayName("Should fail to create movement for non-existent account")
    void createMovement_AccountNotFound_ShouldFail() {
        // Arrange
        Movement movement = Movement.builder()
                .movementType("DEBIT")
                .amount(BigDecimal.valueOf(100))
                .accountId(999L)
                .build();

        when(accountRepository.findById(999L)).thenReturn(Mono.empty());

        // Act & Assert
        StepVerifier.create(accountCrudService.createMovement(movement))
                .expectErrorMatches(throwable ->
                    throwable instanceof NotFoundException &&
                    throwable.getMessage().equals("Account not found")
                )
                .verify();

        verify(accountRepository, times(1)).findById(999L);
        verify(movementRepository, never()).save(any(Movement.class));
    }

    @Test
    @DisplayName("Should get movements by account ID")
    void getMovementsByAccountId_Success() {
        // Arrange
        Movement movement1 = Movement.builder()
                .id(1L)
                .movementType("DEBIT")
                .amount(BigDecimal.valueOf(100))
                .balance(BigDecimal.valueOf(1900))
                .accountId(1L)
                .build();

        Movement movement2 = Movement.builder()
                .id(2L)
                .movementType("CREDIT")
                .amount(BigDecimal.valueOf(500))
                .balance(BigDecimal.valueOf(2400))
                .accountId(1L)
                .build();

        when(movementRepository.findByAccountId(1L))
                .thenReturn(Flux.just(movement1, movement2));

        // Act & Assert
        StepVerifier.create(accountCrudService.getMovementsByAccountId(1L))
                .expectNext(movement1)
                .expectNext(movement2)
                .verifyComplete();

        verify(movementRepository, times(1)).findByAccountId(1L);
    }
}

