package com.retailer.rewards.service;

import com.retailer.rewards.dto.CustomerRewardSummary;
import com.retailer.rewards.dto.MonthlyPoints;
import com.retailer.rewards.exception.InvalidDateRangeException;
import com.retailer.rewards.exception.ResourceNotFoundException;
import com.retailer.rewards.model.Customer;
import com.retailer.rewards.model.Transaction;
import com.retailer.rewards.repository.CustomerRepository;
import com.retailer.rewards.repository.TransactionRepository;
import com.retailer.rewards.service.impl.RewardsServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link RewardsServiceImpl}, focused on correct monthly
 * aggregation, total calculation, and date-range handling.
 */
@ExtendWith(MockitoExtension.class)
class RewardsServiceImplTest {

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private TransactionRepository transactionRepository;

    private RewardsServiceImpl rewardsService;

    private Customer alice;

    @BeforeEach
    void setUp() {
        rewardsService = new RewardsServiceImpl(customerRepository, transactionRepository);
        alice = Customer.builder().id(1L).name("Alice Johnson").email("alice@example.com").build();
    }

    @Test
    void getRewardsForCustomerId_multipleMonths_aggregatesPointsPerMonthAndTotal() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(alice));

        Transaction aprilTx = transaction(alice, "120.00", LocalDate.of(2026, 4, 15)); // 90 pts
        Transaction mayTx1 = transaction(alice, "75.50", LocalDate.of(2026, 5, 3));    // 25 pts
        Transaction mayTx2 = transaction(alice, "200.00", LocalDate.of(2026, 5, 20));  // 250 pts
        Transaction juneTx = transaction(alice, "45.00", LocalDate.of(2026, 6, 1));    // 0 pts

        when(transactionRepository.findByCustomerIdAndDateRange(eq(1L), any(), any()))
                .thenReturn(List.of(aprilTx, mayTx1, mayTx2, juneTx));

        CustomerRewardSummary summary = rewardsService.getRewardsForCustomerId(1L, null, null);

        assertThat(summary.getCustomerId()).isEqualTo(1L);
        assertThat(summary.getCustomerName()).isEqualTo("Alice Johnson");
        assertThat(summary.getTotalPoints()).isEqualTo(90 + 25 + 250 + 0);

        assertThat(summary.getMonthlyPoints()).hasSize(3);
        assertThat(pointsForMonth(summary, 2026, 4)).isEqualTo(90);
        assertThat(pointsForMonth(summary, 2026, 5)).isEqualTo(275);
        assertThat(pointsForMonth(summary, 2026, 6)).isEqualTo(0);
    }

    @Test
    void getRewardsForCustomerId_sameMonthMultipleTransactions_sumsWithinMonth() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(alice));

        Transaction tx1 = transaction(alice, "120.00", LocalDate.of(2026, 4, 5));  // 90 pts
        Transaction tx2 = transaction(alice, "80.00", LocalDate.of(2026, 4, 20));  // 30 pts

        when(transactionRepository.findByCustomerIdAndDateRange(eq(1L), any(), any()))
                .thenReturn(List.of(tx1, tx2));

        CustomerRewardSummary summary = rewardsService.getRewardsForCustomerId(1L, null, null);

        assertThat(summary.getMonthlyPoints()).hasSize(1);
        assertThat(pointsForMonth(summary, 2026, 4)).isEqualTo(120);
        assertThat(summary.getTotalPoints()).isEqualTo(120);
    }

    @Test
    void getRewardsForCustomerId_noTransactions_returnsZeroTotalAndEmptyMonths() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(alice));
        when(transactionRepository.findByCustomerIdAndDateRange(eq(1L), any(), any()))
                .thenReturn(List.of());

        CustomerRewardSummary summary = rewardsService.getRewardsForCustomerId(1L, null, null);

        assertThat(summary.getMonthlyPoints()).isEmpty();
        assertThat(summary.getTotalPoints()).isZero();
    }

    @Test
    void getRewardsForCustomerId_unknownCustomer_throwsResourceNotFoundException() {
        when(customerRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> rewardsService.getRewardsForCustomerId(99L, null, null))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void getRewardsForCustomerId_startAfterEnd_throwsInvalidDateRangeException() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(alice));

        LocalDate start = LocalDate.of(2026, 6, 1);
        LocalDate end = LocalDate.of(2026, 4, 1);

        assertThatThrownBy(() -> rewardsService.getRewardsForCustomerId(1L, start, end))
                .isInstanceOf(InvalidDateRangeException.class);
    }

    @Test
    void getRewardsForCustomerName_existingName_returnsSummary() {
        when(customerRepository.findByNameIgnoreCase("Alice Johnson")).thenReturn(Optional.of(alice));
        when(transactionRepository.findByCustomerIdAndDateRange(eq(1L), any(), any()))
                .thenReturn(List.of(transaction(alice, "100.00", LocalDate.of(2026, 5, 1))));

        CustomerRewardSummary summary = rewardsService.getRewardsForCustomerName("Alice Johnson", null, null);

        assertThat(summary.getTotalPoints()).isEqualTo(50);
    }

    @Test
    void getRewardsForAllCustomers_multipleCustomers_returnsOneSummaryEach() {
        Customer bob = Customer.builder().id(2L).name("Bob Smith").build();
        when(customerRepository.findAll()).thenReturn(List.of(alice, bob));
        when(transactionRepository.findByCustomerIdAndDateRange(eq(1L), any(), any()))
                .thenReturn(List.of(transaction(alice, "120.00", LocalDate.of(2026, 4, 1))));
        when(transactionRepository.findByCustomerIdAndDateRange(eq(2L), any(), any()))
                .thenReturn(List.of(transaction(bob, "60.00", LocalDate.of(2026, 4, 1))));

        List<CustomerRewardSummary> summaries = rewardsService.getRewardsForAllCustomers(null, null);

        assertThat(summaries).hasSize(2);
        assertThat(summaries).extracting(CustomerRewardSummary::getTotalPoints)
                .containsExactlyInAnyOrder(90L, 10L);
    }

    private Transaction transaction(Customer customer, String amount, LocalDate date) {
        return Transaction.builder()
                .customer(customer)
                .amount(new BigDecimal(amount))
                .transactionDate(date)
                .build();
    }

    private long pointsForMonth(CustomerRewardSummary summary, int year, int month) {
        YearMonth target = YearMonth.of(year, month);
        return summary.getMonthlyPoints().stream()
                .filter(mp -> mp.getMonth().equals(target))
                .findFirst()
                .map(MonthlyPoints::getPoints)
                .orElseThrow(() -> new AssertionError("No points found for " + target));
    }
}
