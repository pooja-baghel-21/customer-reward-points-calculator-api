package com.retailer.rewards.config;

import com.retailer.rewards.model.Customer;
import com.retailer.rewards.model.Transaction;
import com.retailer.rewards.repository.CustomerRepository;
import com.retailer.rewards.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Month;

/**
 * Seeds the in-memory H2 database with a demonstration dataset on
 * application startup: four customers with transactions spread across a
 * three month period (April, May, June 2026), chosen to clearly exercise
 * every tier of the points calculation:
 *
 * <ul>
 *     <li>Amounts at or below $50 (0 points)</li>
 *     <li>Amounts strictly between $50 and $100 (1 point/dollar over $50)</li>
 *     <li>Amounts at exactly $100 (50 points, the boundary case)</li>
 *     <li>Amounts over $100 (2 points/dollar over $100, plus 50 base points)</li>
 * </ul>
 */
@Component
@Profile("!test")
@RequiredArgsConstructor
public class DataSeeder {

    private final CustomerRepository customerRepository;
    private final TransactionRepository transactionRepository;

    @EventListener(ApplicationReadyEvent.class)
    public void seed() {
        if (customerRepository.count() > 0) {
            return; // already seeded
        }

        Customer alice = save("Alice Johnson", "alice.johnson@example.com");
        Customer bob = save("Bob Smith", "bob.smith@example.com");
        Customer carla = save("Carla Diaz", "carla.diaz@example.com");
        Customer dev = save("Dev Patel", "dev.patel@example.com");

        // ---- Alice: mix of all three months ----
        amountTransaction(alice, "120.00", 2026, Month.APRIL, 15);   // 90 pts  -> (20*2)+(50*1)
        amountTransaction(alice, "45.00", 2026, Month.APRIL, 22);    // 0 pts   -> below $50
        amountTransaction(alice, "75.50", 2026, Month.MAY, 3);       // 25 pts  -> floor(25.50)=25 *1
        amountTransaction(alice, "200.00", 2026, Month.MAY, 20);     // 250 pts -> (100*2)+(50*1)
        amountTransaction(alice, "100.00", 2026, Month.JUNE, 10);     // 50 pts  -> exactly $100 boundary
        amountTransaction(alice, "59.99", 2026, Month.JUNE, 25);      // 9 pts   -> floor(9.99)=9 *1

        // ---- Bob: smaller, more frequent purchases ----
        amountTransaction(bob, "50.00", 2026, Month.APRIL, 5);       // 0 pts   -> exactly $50 boundary
        amountTransaction(bob, "80.00", 2026, Month.APRIL, 18);      // 30 pts
        amountTransaction(bob, "150.75", 2026, Month.MAY, 9);        // 150 pts -> (50*2)+(50*1)=150, floor(.75) drop
        amountTransaction(bob, "30.00", 2026, Month.JUNE, 2);        // 0 pts
        amountTransaction(bob, "99.99", 2026, Month.JUNE, 14);       // 49 pts  -> floor(49.99)=49 *1

        // ---- Carla: only one month of activity (May) to show partial-range customers ----
        amountTransaction(carla, "500.00", 2026, Month.MAY, 1);      // 850 pts -> (400*2)+(50*1)
        amountTransaction(carla, "65.25", 2026, Month.MAY, 28);      // 15 pts  -> floor(15.25)=15 *1

        // ---- Dev: high spender across all three months ----
        amountTransaction(dev, "1000.00", 2026, Month.APRIL, 1);     // 1850 pts -> (900*2)+(50*1)
        amountTransaction(dev, "250.00", 2026, Month.MAY, 15);       // 350 pts  -> (150*2)+(50*1)
        amountTransaction(dev, "100.01", 2026, Month.JUNE, 30);      // 50 pts   -> floor(.01)=0 over $100, plus 50 base
    }

    private Customer save(String name, String email) {
        return customerRepository.save(Customer.builder().name(name).email(email).build());
    }

    private void amountTransaction(Customer customer, String amount, int year, Month month, int day) {
        Transaction transaction = Transaction.builder()
                .customer(customer)
                .amount(new BigDecimal(amount))
                .transactionDate(LocalDate.of(year, month, day))
                .build();
        transactionRepository.save(transaction);
    }
}
