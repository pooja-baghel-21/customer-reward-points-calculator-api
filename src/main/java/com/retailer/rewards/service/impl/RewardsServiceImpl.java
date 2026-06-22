package com.retailer.rewards.service.impl;

import com.retailer.rewards.dto.CustomerRewardSummary;
import com.retailer.rewards.dto.MonthlyPoints;
import com.retailer.rewards.exception.InvalidDateRangeException;
import com.retailer.rewards.exception.ResourceNotFoundException;
import com.retailer.rewards.model.Customer;
import com.retailer.rewards.model.Transaction;
import com.retailer.rewards.repository.CustomerRepository;
import com.retailer.rewards.repository.TransactionRepository;
import com.retailer.rewards.service.RewardsService;
import com.retailer.rewards.util.RewardPointsCalculator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Default implementation of {@link RewardsService}.
 *
 * <p>Reward points are calculated per-transaction using
 * {@link RewardPointsCalculator}, then aggregated by calendar month for
 * each customer. The total is the sum of all monthly totals within the
 * requested (or full) date range.</p>
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RewardsServiceImpl implements RewardsService {

    private final CustomerRepository customerRepository;
    private final TransactionRepository transactionRepository;

    @Override
    public CustomerRewardSummary getRewardsForCustomerId(
            Long customerId, LocalDate startDate, LocalDate endDate) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Customer with id " + customerId + " not found"));
        return buildSummaryForCustomer(customer, startDate, endDate);
    }

    @Override
    public CustomerRewardSummary getRewardsForCustomerName(
            String customerName, LocalDate startDate, LocalDate endDate) {
        Customer customer = customerRepository.findByNameIgnoreCase(customerName)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Customer with name '" + customerName + "' not found"));
        return buildSummaryForCustomer(customer, startDate, endDate);
    }

    @Override
    public List<CustomerRewardSummary> getRewardsForAllCustomers(LocalDate startDate, LocalDate endDate) {
        return customerRepository.findAll().stream()
                .map(customer -> buildSummaryForCustomer(customer, startDate, endDate))
                .collect(Collectors.toList());
    }

    /**
     * Builds the monthly-breakdown + total reward summary for a single
     * customer, restricted to the given (optional) inclusive date range.
     */
    private CustomerRewardSummary buildSummaryForCustomer(
            Customer customer, LocalDate startDate, LocalDate endDate) {
        LocalDate[] range = resolveDateRange(startDate, endDate);

        List<Transaction> transactions = transactionRepository
                .findByCustomerIdAndDateRange(customer.getId(), range[0], range[1]);

        Map<YearMonth, Long> pointsByMonth = new TreeMap<>();
        long totalPoints = 0;

        for (Transaction transaction : transactions) {
            long points = RewardPointsCalculator.calculate(transaction.getAmount());
            YearMonth month = YearMonth.from(transaction.getTransactionDate());
            pointsByMonth.merge(month, points, Long::sum);
            totalPoints += points;
        }

        List<MonthlyPoints> monthlyPoints = pointsByMonth.entrySet().stream()
                .map(entry -> MonthlyPoints.builder()
                        .month(entry.getKey())
                        .points(entry.getValue())
                        .build())
                .collect(Collectors.toList());

        return CustomerRewardSummary.builder()
                .customerId(customer.getId())
                .customerName(customer.getName())
                .monthlyPoints(monthlyPoints)
                .totalPoints(totalPoints)
                .build();
    }

    /**
     * Resolves an optional start/end date pair into a concrete inclusive
     * range, defaulting to a very wide range when not supplied, and
     * validating that start is not after end.
     */
    private LocalDate[] resolveDateRange(LocalDate startDate, LocalDate endDate) {
        LocalDate resolvedStart = startDate != null ? startDate : LocalDate.of(1900, 1, 1);
        LocalDate resolvedEnd = endDate != null ? endDate : LocalDate.of(9999, 12, 31);

        if (resolvedStart.isAfter(resolvedEnd)) {
            throw new InvalidDateRangeException(
                    "startDate (" + startDate + ") must not be after endDate (" + endDate + ")");
        }
        return new LocalDate[] { resolvedStart, resolvedEnd };
    }
}
