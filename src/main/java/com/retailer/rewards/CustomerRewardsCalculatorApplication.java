package com.retailer.rewards;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for the Customer Rewards Program application.
 *
 * <p>This application calculates monthly and total reward points earned by
 * customers based on their transaction history, exposed via a REST API.</p>
 */
@SpringBootApplication
public class CustomerRewardsCalculatorApplication {

    public static void main(String[] args) {
        SpringApplication.run(CustomerRewardsCalculatorApplication.class, args);
    }
}
