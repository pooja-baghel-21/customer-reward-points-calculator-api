package com.retailer.rewards.service.impl;

import com.retailer.rewards.dto.TransactionRequest;
import com.retailer.rewards.dto.TransactionResponse;
import com.retailer.rewards.exception.InvalidDateRangeException;
import com.retailer.rewards.exception.ResourceNotFoundException;
import com.retailer.rewards.model.Customer;
import com.retailer.rewards.model.Transaction;
import com.retailer.rewards.repository.CustomerRepository;
import com.retailer.rewards.repository.TransactionRepository;
import com.retailer.rewards.service.TransactionService;
import com.retailer.rewards.util.RewardPointsCalculator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * Default implementation of {@link TransactionService}.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;
    private final CustomerRepository customerRepository;

    @Override
    public TransactionResponse recordTransaction(TransactionRequest request) {
        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Customer with id " + request.getCustomerId() + " not found"));

        Transaction transaction = Transaction.builder()
                .customer(customer)
                .amount(request.getAmount())
                .transactionDate(request.getTransactionDate())
                .build();

        Transaction saved = transactionRepository.save(transaction);
        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TransactionResponse> getTransactionsForCustomer(
            Long customerId, LocalDate startDate, LocalDate endDate) {
        if (!customerRepository.existsById(customerId)) {
            throw new ResourceNotFoundException("Customer with id " + customerId + " not found");
        }

        LocalDate[] range = resolveDateRange(startDate, endDate);
        List<Transaction> transactions = transactionRepository
                .findByCustomerIdAndDateRange(customerId, range[0], range[1]);

        return transactions.stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TransactionResponse> getAllTransactions(LocalDate startDate, LocalDate endDate) {
        LocalDate[] range = resolveDateRange(startDate, endDate);
        List<Transaction> transactions = transactionRepository.findByDateRange(range[0], range[1]);
        return transactions.stream().map(this::toResponse).toList();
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

    private TransactionResponse toResponse(Transaction transaction) {
        return TransactionResponse.builder()
                .id(transaction.getId())
                .customerId(transaction.getCustomer().getId())
                .customerName(transaction.getCustomer().getName())
                .amount(transaction.getAmount())
                .transactionDate(transaction.getTransactionDate())
                .pointsEarned(RewardPointsCalculator.calculate(transaction.getAmount()))
                .build();
    }
}
