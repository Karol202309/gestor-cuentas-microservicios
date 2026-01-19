package com.company.customer.interfaceadapter.controller;

import com.company.customer.domain.entity.Customer;
import com.company.customer.usecase.customer.CustomerCrudUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import jakarta.validation.Valid;

@Slf4j
@RestController
@RequestMapping("/api/v1/customers")
@RequiredArgsConstructor
@Tag(name = "Customer Management", description = "APIs for managing customers")
public class CustomersController {

    private final CustomerCrudUseCase customerCrudUseCase;

    @Operation(summary = "Create a new customer", description = "Creates a new customer in the system and automatically creates a default SAVINGS account")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Customer created successfully with default account",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = Customer.class))),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "409", description = "Customer identification already exists"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping(produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<Customer>> createCustomer(@Valid @RequestBody Customer customer) {
        log.info("Creating customer: {}", customer.getName());
        return customerCrudUseCase.createCustomer(customer)
                .map(created -> ResponseEntity.status(HttpStatus.CREATED).body(created))
                .doOnSuccess(response -> log.info("Customer created successfully with ID: {}", response.getBody().getId()));
    }

    @Operation(summary = "Get customer by ID", description = "Retrieves a customer by their unique identifier")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Customer found",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = Customer.class))),
            @ApiResponse(responseCode = "404", description = "Customer not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<Customer>> getCustomerById(
            @Parameter(description = "ID of the customer to retrieve", required = true, example = "1")
            @PathVariable Long id) {
        log.info("Fetching customer with ID: {}", id);
        return customerCrudUseCase.getCustomerById(id)
                .map(ResponseEntity::ok)
                .doOnSuccess(response -> log.debug("Customer found: {}", response.getBody()));
    }

    @Operation(summary = "Get all customers", description = "Retrieves a list of all customers in the system")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "List of customers retrieved successfully"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public Flux<Customer> getAllCustomers() {
        log.info("Fetching all customers");
        return customerCrudUseCase.getAllCustomers()
                .doOnComplete(() -> log.info("All customers fetched successfully"));
    }

    @Operation(summary = "Update customer", description = "Updates an existing customer's information")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Customer updated successfully",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = Customer.class))),
            @ApiResponse(responseCode = "404", description = "Customer not found"),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PutMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<Customer>> updateCustomer(
            @Parameter(description = "ID of the customer to update", required = true, example = "1")
            @PathVariable Long id,
            @Valid @RequestBody Customer customer) {
        log.info("Updating customer with ID: {}", id);
        return customerCrudUseCase.updateCustomer(id, customer)
                .map(ResponseEntity::ok)
                .doOnSuccess(response -> log.info("Customer updated successfully: {}", id));
    }

    @Operation(summary = "Delete customer", description = "Deletes a customer from the system")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Customer deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Customer not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @DeleteMapping("/{id}")
    public Mono<ResponseEntity<Void>> deleteCustomer(
            @Parameter(description = "ID of the customer to delete", required = true, example = "1")
            @PathVariable Long id) {
        log.info("Deleting customer with ID: {}", id);
        return customerCrudUseCase.deleteCustomer(id)
                .then(Mono.just(ResponseEntity.noContent().<Void>build()))
                .doOnSuccess(response -> log.info("Customer deleted successfully: {}", id));
    }
}

