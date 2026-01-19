package com.company.customer.usecase.customer;

import com.company.customer.domain.entity.Customer;
import com.company.customer.domain.exception.NotFoundException;
import com.company.customer.infrastructure.client.AccountServiceClient;
import com.company.customer.infrastructure.persistence.repository.CustomerRepositoryImpl;
import com.company.customer.interfaceadapter.dto.AccountResponse;
import com.company.customer.interfaceadapter.dto.CreateAccountRequest;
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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Customer CRUD Service Unit Tests")
class CustomerCrudServiceTest {

    @Mock
    private CustomerRepositoryImpl customerRepository;

    @Mock
    private AccountServiceClient accountServiceClient;

    @InjectMocks
    private CustomerCrudService customerCrudService;

    private Customer testCustomer;
    private AccountResponse testAccountResponse;

    @BeforeEach
    void setUp() {
        testCustomer = new Customer();
        testCustomer.setId(1L);
        testCustomer.setName("John Doe");
        testCustomer.setGender("MALE");
        testCustomer.setAge(30);
        testCustomer.setIdentification("1234567890");
        testCustomer.setAddress("123 Main St");
        testCustomer.setPhone("555-1234");
        testCustomer.setPassword("password123");
        testCustomer.setStatus(true);

        testAccountResponse = new AccountResponse();
        testAccountResponse.setId(1L);
        testAccountResponse.setAccountNumber("ACC-1");
        testAccountResponse.setAccountType("SAVINGS");
        testAccountResponse.setInitialBalance(BigDecimal.ZERO);
        testAccountResponse.setStatus(true);
    }

    @Test
    @DisplayName("Should create customer successfully")
    void testCreateCustomer_Success() {
        // Arrange
        when(customerRepository.save(any(Customer.class))).thenReturn(Mono.just(testCustomer));
        when(accountServiceClient.createAccount(any(CreateAccountRequest.class)))
                .thenReturn(Mono.just(testAccountResponse));

        // Act & Assert
        StepVerifier.create(customerCrudService.createCustomer(testCustomer))
                .expectNextMatches(customer -> customer.getName().equals("John Doe") && customer.getId().equals(1L))
                .verifyComplete();

        verify(customerRepository, times(1)).save(any(Customer.class));
        verify(accountServiceClient, times(1)).createAccount(any(CreateAccountRequest.class));
    }

    @Test
    @DisplayName("Should get customer by ID successfully")
    void testGetCustomerById_Success() {
        // Arrange
        when(customerRepository.findById(1L)).thenReturn(Mono.just(testCustomer));

        // Act & Assert
        StepVerifier.create(customerCrudService.getCustomerById(1L))
                .expectNextMatches(customer -> customer.getId().equals(1L) && customer.getName().equals("John Doe"))
                .verifyComplete();

        verify(customerRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Should throw NotFoundException when customer not found")
    void testGetCustomerById_NotFound() {
        // Arrange
        when(customerRepository.findById(anyLong())).thenReturn(Mono.empty());

        // Act & Assert
        StepVerifier.create(customerCrudService.getCustomerById(999L))
                .expectError(NotFoundException.class)
                .verify();

        verify(customerRepository, times(1)).findById(999L);
    }

    @Test
    @DisplayName("Should get all customers successfully")
    void testGetAllCustomers_Success() {
        // Arrange
        Customer customer2 = new Customer();
        customer2.setId(2L);
        customer2.setName("Jane Smith");

        when(customerRepository.findAll()).thenReturn(Flux.just(testCustomer, customer2));

        // Act & Assert
        StepVerifier.create(customerCrudService.getAllCustomers())
                .expectNextMatches(customer -> customer.getName().equals("John Doe"))
                .expectNextMatches(customer -> customer.getName().equals("Jane Smith"))
                .verifyComplete();

        verify(customerRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Should update customer successfully")
    void testUpdateCustomer_Success() {
        // Arrange
        Customer updatedCustomer = new Customer();
        updatedCustomer.setName("John Updated");
        updatedCustomer.setAge(35);

        when(customerRepository.existsById(1L)).thenReturn(Mono.just(true));
        when(customerRepository.save(any(Customer.class))).thenReturn(Mono.just(updatedCustomer));

        // Act & Assert
        StepVerifier.create(customerCrudService.updateCustomer(1L, updatedCustomer))
                .expectNextMatches(customer -> customer.getName().equals("John Updated"))
                .verifyComplete();

        verify(customerRepository, times(1)).existsById(1L);
        verify(customerRepository, times(1)).save(any(Customer.class));
    }

    @Test
    @DisplayName("Should throw NotFoundException when updating non-existent customer")
    void testUpdateCustomer_NotFound() {
        // Arrange
        when(customerRepository.existsById(anyLong())).thenReturn(Mono.just(false));

        // Act & Assert
        StepVerifier.create(customerCrudService.updateCustomer(999L, testCustomer))
                .expectError(NotFoundException.class)
                .verify();

        verify(customerRepository, times(1)).existsById(999L);
        verify(customerRepository, never()).save(any(Customer.class));
    }

    @Test
    @DisplayName("Should delete customer successfully")
    void testDeleteCustomer_Success() {
        // Arrange
        when(customerRepository.existsById(1L)).thenReturn(Mono.just(true));
        when(customerRepository.deleteById(1L)).thenReturn(Mono.empty());

        // Act & Assert
        StepVerifier.create(customerCrudService.deleteCustomer(1L))
                .verifyComplete();

        verify(customerRepository, times(1)).existsById(1L);
        verify(customerRepository, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("Should throw NotFoundException when deleting non-existent customer")
    void testDeleteCustomer_NotFound() {
        // Arrange
        when(customerRepository.existsById(anyLong())).thenReturn(Mono.just(false));

        // Act & Assert
        StepVerifier.create(customerCrudService.deleteCustomer(999L))
                .expectError(NotFoundException.class)
                .verify();

        verify(customerRepository, times(1)).existsById(999L);
        verify(customerRepository, never()).deleteById(anyLong());
    }
}



