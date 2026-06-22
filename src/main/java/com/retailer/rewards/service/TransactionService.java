package com.retailer.rewards.service;

import com.retailer.rewards.dto.TransactionRequest;
import com.retailer.rewards.dto.TransactionResponse;

import java.time.LocalDate;
import java.util.List;

/**
 * Service abstraction for transaction recording and retrieval operations.
 */
public interface TransactionService {

    TransactionResponse recordTransaction(TransactionRequest request);

    List<TransactionResponse> getTransactionsForCustomer(Long customerId, LocalDate startDate, LocalDate endDate);

    List<TransactionResponse> getAllTransactions(LocalDate startDate, LocalDate endDate);
}
