package com.company.customer.infrastructure.persistence.repository;

import com.company.customer.domain.entity.Customer;
import com.company.customer.infrastructure.persistence.entity.CustomerEntity;
import com.company.customer.infrastructure.persistence.jpa.CustomerJpaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.test.StepVerifier;

import java.util.Arrays;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Customer Repository Implementation Unit Tests")
class CustomerRepositoryImplTest {

    @Mock
    private CustomerJpaRepository customerJpaRepository;

    @InjectMocks
    private CustomerRepositoryImpl customerRepository;

    private CustomerEntity testEntity;
    private Customer testCustomer;

    @BeforeEach
    void setUp() {
        testEntity = CustomerEntity.builder()
                .id(1L)
                .name("John Doe")
                .gender("MALE")
                .age(30)
                .identification("1234567890")
                .address("123 Main St")
                .phone("555-1234")
                .password("password123")
                .status(true)
                .build();

        testCustomer = new Customer();
        testCustomer.setId(1L);
        testCustomer.setName("John Doe");
        testCustomer.setGender("MALE");
        testCustomer.setAge(30);
    }

    @Test
    @DisplayName("Should save customer entity successfully")
    void testSave_Success() {
        // Arrange
        when(customerJpaRepository.save(any(CustomerEntity.class))).thenReturn(testEntity);

        // Act & Assert
        StepVerifier.create(customerRepository.save(testCustomer))
                .expectNextMatches(customer -> customer.getName().equals("John Doe"))
                .verifyComplete();

        verify(customerJpaRepository, times(1)).save(any(CustomerEntity.class));
    }

    @Test
    @DisplayName("Should find customer by ID successfully")
    void testFindById_Success() {
        // Arrange
        when(customerJpaRepository.findById(1L)).thenReturn(Optional.of(testEntity));

        // Act & Assert
        StepVerifier.create(customerRepository.findById(1L))
                .expectNextMatches(customer -> customer.getName().equals("John Doe"))
                .verifyComplete();

        verify(customerJpaRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Should return empty when customer not found by ID")
    void testFindById_NotFound() {
        // Arrange
        when(customerJpaRepository.findById(anyLong())).thenReturn(Optional.empty());

        // Act & Assert
        StepVerifier.create(customerRepository.findById(999L))
                .verifyComplete();

        verify(customerJpaRepository, times(1)).findById(999L);
    }

    @Test
    @DisplayName("Should find all customers successfully")
    void testFindAll_Success() {
        // Arrange
        CustomerEntity entity2 = CustomerEntity.builder()
                .id(2L)
                .name("Jane Smith")
                .gender("FEMALE")
                .age(28)
                .identification("0987654321")
                .address("456 Oak Ave")
                .phone("555-5678")
                .password("password456")
                .status(true)
                .build();

        when(customerJpaRepository.findAll()).thenReturn(Arrays.asList(testEntity, entity2));

        // Act & Assert
        StepVerifier.create(customerRepository.findAll())
                .expectNextMatches(customer -> customer.getName().equals("John Doe"))
                .expectNextMatches(customer -> customer.getName().equals("Jane Smith"))
                .verifyComplete();

        verify(customerJpaRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Should delete customer by ID successfully")
    void testDeleteById_Success() {
        // Arrange
        doNothing().when(customerJpaRepository).deleteById(1L);

        // Act & Assert
        StepVerifier.create(customerRepository.deleteById(1L))
                .verifyComplete();

        verify(customerJpaRepository, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("Should check if customer exists by ID")
    void testExistsById_True() {
        // Arrange
        when(customerJpaRepository.existsById(1L)).thenReturn(true);

        // Act & Assert
        StepVerifier.create(customerRepository.existsById(1L))
                .expectNext(true)
                .verifyComplete();

        verify(customerJpaRepository, times(1)).existsById(1L);
    }

    @Test
    @DisplayName("Should return false when customer does not exist")
    void testExistsById_False() {
        // Arrange
        when(customerJpaRepository.existsById(anyLong())).thenReturn(false);

        // Act & Assert
        StepVerifier.create(customerRepository.existsById(999L))
                .expectNext(false)
                .verifyComplete();

        verify(customerJpaRepository, times(1)).existsById(999L);
    }
}



