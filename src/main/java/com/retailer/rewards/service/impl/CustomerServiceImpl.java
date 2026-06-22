package com.retailer.rewards.service.impl;

import com.retailer.rewards.dto.CustomerRequest;
import com.retailer.rewards.dto.CustomerResponse;
import com.retailer.rewards.exception.DuplicateResourceException;
import com.retailer.rewards.exception.ResourceNotFoundException;
import com.retailer.rewards.model.Customer;
import com.retailer.rewards.repository.CustomerRepository;
import com.retailer.rewards.service.CustomerService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Default implementation of {@link CustomerService}.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;

    @Override
    public CustomerResponse createCustomer(CustomerRequest request) {
        if (customerRepository.existsByNameIgnoreCase(request.getName())) {
            throw new DuplicateResourceException(
                    "A customer with name '" + request.getName() + "' already exists");
        }

        Customer customer = Customer.builder()
                .name(request.getName())
                .email(request.getEmail())
                .build();

        Customer saved = customerRepository.save(customer);
        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerResponse getCustomerById(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer with id " + id + " not found"));
        return toResponse(customer);
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerResponse getCustomerByName(String name) {
        Customer customer = customerRepository.findByNameIgnoreCase(name)
                .orElseThrow(() -> new ResourceNotFoundException("Customer with name '" + name + "' not found"));
        return toResponse(customer);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CustomerResponse> getAllCustomers() {
        return customerRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    private CustomerResponse toResponse(Customer customer) {
        return CustomerResponse.builder()
                .id(customer.getId())
                .name(customer.getName())
                .email(customer.getEmail())
                .build();
    }
}
