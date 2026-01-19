package com.example.accounts.infrastructure.persistence.repository;

import com.example.accounts.domain.entity.Movement;
import com.example.accounts.infrastructure.persistence.entity.MovementEntity;
import com.example.accounts.infrastructure.persistence.jpa.MovementJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class MovementRepositoryImpl {

    private final MovementJpaRepository jpaRepository;

    public Mono<Movement> save(Movement movement) {
        MovementEntity entity = toEntity(movement);
        return jpaRepository.save(entity).map(this::toDomain);
    }

    public Mono<Movement> findById(Long id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    public Flux<Movement> findAll() {
        return jpaRepository.findAll().map(this::toDomain);
    }

    public Flux<Movement> findByAccountId(Long accountId) {
        return jpaRepository.findByAccountIdOrderByDateDesc(accountId).map(this::toDomain);
    }

    public Flux<Movement> findByAccountIdAndDateRange(Long accountId, LocalDateTime startDate, LocalDateTime endDate) {
        return jpaRepository.findByAccountIdAndDateRange(accountId, startDate, endDate).map(this::toDomain);
    }

    public Mono<Void> deleteById(Long id) {
        return jpaRepository.deleteById(id);
    }

    private MovementEntity toEntity(Movement movement) {
        return MovementEntity.builder()
                .id(movement.getId())
                .movementDate(movement.getMovementDate())
                .movementType(movement.getMovementType())
                .amount(movement.getAmount())
                .balance(movement.getBalance())
                .accountId(movement.getAccountId())
                .build();
    }

    private Movement toDomain(MovementEntity entity) {
        return Movement.builder()
                .id(entity.getId())
                .movementDate(entity.getMovementDate())
                .movementType(entity.getMovementType())
                .amount(entity.getAmount())
                .balance(entity.getBalance())
                .accountId(entity.getAccountId())
                .build();
    }
}

