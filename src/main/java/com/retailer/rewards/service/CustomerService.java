package com.retailer.rewards.service;

import com.retailer.rewards.dto.CustomerRequest;
import com.retailer.rewards.dto.CustomerResponse;

import java.util.List;

/**
 * Service abstraction for customer management operations.
 */
public interface CustomerService {

    CustomerResponse createCustomer(CustomerRequest request);

    CustomerResponse getCustomerById(Long id);

    CustomerResponse getCustomerByName(String name);

    List<CustomerResponse> getAllCustomers();
}
