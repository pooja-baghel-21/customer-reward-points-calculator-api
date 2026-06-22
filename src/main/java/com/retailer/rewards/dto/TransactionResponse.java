package com.retailer.rewards.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Response payload representing a recorded transaction along with the
 * reward points it earned.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Transaction details including points earned")
public class TransactionResponse {

    @Schema(description = "Unique identifier of the transaction", example = "1")
    private Long id;

    @Schema(description = "Identifier of the customer who made the purchase", example = "1")
    private Long customerId;

    @Schema(description = "Name of the customer who made the purchase", example = "Alice Johnson")
    private String customerName;

    @Schema(description = "Dollar amount of the purchase", example = "120.00")
    private BigDecimal amount;

    @Schema(description = "Date the purchase was made", example = "2026-04-15")
    private LocalDate transactionDate;

    @Schema(description = "Reward points earned for this transaction", example = "90")
    private long pointsEarned;
}
