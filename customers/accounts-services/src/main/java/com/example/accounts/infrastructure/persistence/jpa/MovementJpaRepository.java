package com.example.accounts.infrastructure.persistence.jpa;

import com.example.accounts.infrastructure.persistence.entity.MovementEntity;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;

import java.time.LocalDateTime;

@Repository
public interface MovementJpaRepository extends ReactiveCrudRepository<MovementEntity, Long> {

    Flux<MovementEntity> findByAccountId(Long accountId);

    @Query("SELECT * FROM movements WHERE account_id = :accountId ORDER BY movement_date DESC")
    Flux<MovementEntity> findByAccountIdOrderByDateDesc(Long accountId);

    @Query("SELECT * FROM movements WHERE account_id = :accountId " +
           "AND movement_date BETWEEN :startDate AND :endDate " +
           "ORDER BY movement_date DESC")
    Flux<MovementEntity> findByAccountIdAndDateRange(Long accountId, LocalDateTime startDate, LocalDateTime endDate);
}

