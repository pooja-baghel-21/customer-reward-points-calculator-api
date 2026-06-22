package com.retailer.rewards.repository;

import com.retailer.rewards.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * Repository for {@link Transaction} persistence operations.
 *
 * <p>Provides query-level filtering by customer and/or date range so that
 * filtering happens in the database rather than in application memory.</p>
 */
@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    /**
     * Find all transactions for a given customer within an inclusive date range.
     */
    @Query("SELECT t FROM Transaction t WHERE t.customer.id = :customerId " +
           "AND t.transactionDate BETWEEN :startDate AND :endDate " +
           "ORDER BY t.transactionDate ASC")
    List<Transaction> findByCustomerIdAndDateRange(
            @Param("customerId") Long customerId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    /**
     * Find all transactions across all customers within an inclusive date range.
     */
    @Query("SELECT t FROM Transaction t WHERE t.transactionDate BETWEEN :startDate AND :endDate " +
           "ORDER BY t.customer.id ASC, t.transactionDate ASC")
    List<Transaction> findByDateRange(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    /**
     * Find all transactions belonging to a specific customer, ordered by date.
     */
    List<Transaction> findByCustomerIdOrderByTransactionDateAsc(Long customerId);
}
