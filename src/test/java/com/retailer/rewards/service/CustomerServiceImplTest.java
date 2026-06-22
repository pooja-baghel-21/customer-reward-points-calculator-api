package com.retailer.rewards.service;

import com.retailer.rewards.dto.CustomerRequest;
import com.retailer.rewards.dto.CustomerResponse;
import com.retailer.rewards.exception.DuplicateResourceException;
import com.retailer.rewards.exception.ResourceNotFoundException;
import com.retailer.rewards.model.Customer;
import com.retailer.rewards.repository.CustomerRepository;
import com.retailer.rewards.service.impl.CustomerServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link CustomerServiceImpl}.
 */
@ExtendWith(MockitoExtension.class)
class CustomerServiceImplTest {

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private CustomerServiceImpl customerService;

    private Customer alice;

    @BeforeEach
    void setUp() {
        alice = Customer.builder().id(1L).name("Alice Johnson").email("alice@example.com").build();
    }

    @Test
    void createCustomer_uniqueName_savesAndReturnsCustomer() {
        CustomerRequest request = CustomerRequest.builder().name("Alice Johnson").email("alice@example.com").build();
        when(customerRepository.existsByNameIgnoreCase("Alice Johnson")).thenReturn(false);
        when(customerRepository.save(any(Customer.class))).thenReturn(alice);

        CustomerResponse response = customerService.createCustomer(request);

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getName()).isEqualTo("Alice Johnson");
        verify(customerRepository).save(any(Customer.class));
    }

    @Test
    void createCustomer_duplicateName_throwsDuplicateResourceException() {
        CustomerRequest request = CustomerRequest.builder().name("Alice Johnson").email("alice@example.com").build();
        when(customerRepository.existsByNameIgnoreCase("Alice Johnson")).thenReturn(true);

        assertThatThrownBy(() -> customerService.createCustomer(request))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("Alice Johnson");

        verify(customerRepository, never()).save(any());
    }

    @Test
    void getCustomerById_existingId_returnsCustomer() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(alice));

        CustomerResponse response = customerService.getCustomerById(1L);

        assertThat(response.getName()).isEqualTo("Alice Johnson");
    }

    @Test
    void getCustomerById_missingId_throwsResourceNotFoundException() {
        when(customerRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> customerService.getCustomerById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void getCustomerByName_existingName_returnsCustomer() {
        when(customerRepository.findByNameIgnoreCase("alice johnson")).thenReturn(Optional.of(alice));

        CustomerResponse response = customerService.getCustomerByName("alice johnson");

        assertThat(response.getId()).isEqualTo(1L);
    }

    @Test
    void getCustomerByName_missingName_throwsResourceNotFoundException() {
        when(customerRepository.findByNameIgnoreCase("Unknown")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> customerService.getCustomerByName("Unknown"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void getAllCustomers_returnsAllMappedCustomers() {
        Customer bob = Customer.builder().id(2L).name("Bob Smith").email("bob@example.com").build();
        when(customerRepository.findAll()).thenReturn(List.of(alice, bob));

        List<CustomerResponse> result = customerService.getAllCustomers();

        assertThat(result).hasSize(2);
        assertThat(result).extracting(CustomerResponse::getName)
                .containsExactly("Alice Johnson", "Bob Smith");
    }
}
