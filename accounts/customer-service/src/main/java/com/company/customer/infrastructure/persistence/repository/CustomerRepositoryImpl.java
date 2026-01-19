package com.company.customer.infrastructure.persistence.repository;

import com.company.customer.domain.entity.Customer;
import com.company.customer.infrastructure.persistence.entity.CustomerEntity;
import com.company.customer.infrastructure.persistence.jpa.CustomerJpaRepository;
import com.company.customer.interfaceadapter.mapper.CustomerApiMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Slf4j
@Repository
@RequiredArgsConstructor
public class CustomerRepositoryImpl {

    private final CustomerJpaRepository customerJpaRepository;

    public Mono<Customer> save(Customer customer) {
        log.debug("Saving customer to database: {}", customer.getName());
        return Mono.fromCallable(() -> {
            CustomerEntity entity = CustomerApiMapper.toEntity(customer);
            CustomerEntity savedEntity = customerJpaRepository.save(entity);
            log.trace("Customer saved with ID: {}", savedEntity.getId());
            return CustomerApiMapper.toDomain(savedEntity);
        }).subscribeOn(Schedulers.boundedElastic());
    }

    public Mono<Customer> findById(Long id) {
        log.debug("Finding customer by ID: {}", id);
        return Mono.fromCallable(() -> customerJpaRepository.findById(id))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMap(optional -> optional.map(entity -> Mono.just(CustomerApiMapper.toDomain(entity)))
                        .orElse(Mono.empty()));
    }

    public Flux<Customer> findAll() {
        log.debug("Finding all customers");
        return Flux.defer(() -> Flux.fromIterable(customerJpaRepository.findAll()))
                .map(CustomerApiMapper::toDomain)
                .subscribeOn(Schedulers.boundedElastic());
    }

    public Mono<Void> deleteById(Long id) {
        log.debug("Deleting customer with ID: {}", id);
        return Mono.fromRunnable(() -> customerJpaRepository.deleteById(id))
                .subscribeOn(Schedulers.boundedElastic())
                .then();
    }

    public Mono<Boolean> existsById(Long id) {
        log.trace("Checking if customer exists with ID: {}", id);
        return Mono.fromCallable(() -> customerJpaRepository.existsById(id))
                .subscribeOn(Schedulers.boundedElastic());
    }
}


