package com.example.accounts.infrastructure.persistence.jpa;

import com.example.accounts.infrastructure.persistence.entity.AccountEntity;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface AccountJpaRepository extends ReactiveCrudRepository<AccountEntity, Long> {

    Mono<AccountEntity> findByAccountNumber(String accountNumber);

    Flux<AccountEntity> findByCustomerId(Long customerId);

    @Query("SELECT * FROM accounts WHERE customer_id = :customerId AND status = true")
    Flux<AccountEntity> findActiveAccountsByCustomerId(Long customerId);
}



