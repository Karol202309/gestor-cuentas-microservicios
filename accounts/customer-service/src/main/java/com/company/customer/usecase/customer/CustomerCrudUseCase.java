package com.company.customer.usecase.customer;

import com.company.customer.domain.entity.Customer;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface CustomerCrudUseCase {
    Mono<Customer> createCustomer(Customer customer);
    Mono<Customer> getCustomerById(Long id);
    Flux<Customer> getAllCustomers();
    Mono<Customer> updateCustomer(Long id, Customer customer);
    Mono<Void> deleteCustomer(Long id);
}
