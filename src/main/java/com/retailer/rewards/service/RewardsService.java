package com.retailer.rewards.service;

import com.retailer.rewards.dto.CustomerRewardSummary;

import java.time.LocalDate;
import java.util.List;

/**
 * Service abstraction for calculating customer reward points, broken down
 * by month and totaled, optionally filtered by date range and/or customer.
 */
public interface RewardsService {

    /**
     * Calculates the reward summary (monthly breakdown + total) for a
     * single customer identified by id, within an optional date range.
     */
    CustomerRewardSummary getRewardsForCustomerId(Long customerId, LocalDate startDate, LocalDate endDate);

    /**
     * Calculates the reward summary (monthly breakdown + total) for a
     * single customer identified by name, within an optional date range.
     */
    CustomerRewardSummary getRewardsForCustomerName(String customerName, LocalDate startDate, LocalDate endDate);

    /**
     * Calculates the reward summary (monthly breakdown + total) for every
     * customer in the system, within an optional date range.
     */
    List<CustomerRewardSummary> getRewardsForAllCustomers(LocalDate startDate, LocalDate endDate);
}
