package com.company.customer.usecase.customer;

import com.company.customer.domain.entity.Customer;
import com.company.customer.domain.exception.NotFoundException;
import com.company.customer.infrastructure.persistence.repository.CustomerRepositoryImpl;
import com.company.customer.infrastructure.client.AccountServiceClient;
import com.company.customer.interfaceadapter.dto.CreateAccountRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;

@Slf4j
@Service
@RequiredArgsConstructor
public class CustomerCrudService implements CustomerCrudUseCase {

    private final CustomerRepositoryImpl customerRepository;
    private final AccountServiceClient accountServiceClient;

    @Override
    public Mono<Customer> createCustomer(Customer customer) {
        log.info("Creating new customer with name: {}", customer.getName());
        return customerRepository.save(customer)
                .flatMap(savedCustomer -> {
                    log.info("Customer saved successfully with ID: {}", savedCustomer.getId());
                    return createDefaultAccount(savedCustomer)
                            .map(account -> {
                                log.info("Default account created for customer ID: {}", savedCustomer.getId());
                                return savedCustomer;
                            })
                            .onErrorResume(error -> {
                                log.warn("Failed to create default account for customer ID: {}, continuing without account",
                                        savedCustomer.getId(), error);
                                return Mono.just(savedCustomer);
                            });
                })
                .doOnSuccess(savedCustomer -> log.debug("Customer created successfully with ID: {}", savedCustomer.getId()));
    }

    private Mono<?> createDefaultAccount(Customer customer) {
        log.info("Creating default account for customer: {} with ID: {}", customer.getName(), customer.getId());

        CreateAccountRequest accountRequest = CreateAccountRequest.builder()
                .accountNumber(generateAccountNumber(customer.getId()))
                .accountType("SAVINGS")
                .initialBalance(BigDecimal.ZERO)
                .status(true)
                .customerId(customer.getId())
                .build();

        return accountServiceClient.createAccount(accountRequest);
    }

    private String generateAccountNumber(Long customerId) {
        return String.format("ACC%010d", customerId);
    }

    @Override
    public Mono<Customer> getCustomerById(Long id) {
        log.debug("Fetching customer with ID: {}", id);
        return customerRepository.findById(id)
                .switchIfEmpty(Mono.error(new NotFoundException("Customer not found with ID: " + id)))
                .doOnNext(customer -> log.debug("Customer found: {}", id));
    }

    @Override
    public Flux<Customer> getAllCustomers() {
        log.info("Fetching all customers");
        return customerRepository.findAll()
                .doOnComplete(() -> log.debug("All customers fetched"));
    }

    @Override
    public Mono<Customer> updateCustomer(Long id, Customer customer) {
        log.info("Updating customer with ID: {}", id);
        return customerRepository.existsById(id)
                .flatMap(exists -> {
                    if (!exists) {
                        log.error("Cannot update - Customer not found with ID: {}", id);
                        return Mono.error(new NotFoundException("Customer not found with ID: " + id));
                    }
                    customer.setId(id);
                    return customerRepository.save(customer)
                            .doOnSuccess(updatedCustomer -> log.debug("Customer updated successfully with ID: {}", id));
                });
    }

    @Override
    public Mono<Void> deleteCustomer(Long id) {
        log.info("Deleting customer with ID: {}", id);
        return customerRepository.existsById(id)
                .flatMap(exists -> {
                    if (!exists) {
                        log.error("Cannot delete - Customer not found with ID: {}", id);
                        return Mono.error(new NotFoundException("Customer not found with ID: " + id));
                    }
                    return customerRepository.deleteById(id)
                            .doOnSuccess(v -> log.debug("Customer deleted successfully with ID: {}", id));
                });
    }
}


