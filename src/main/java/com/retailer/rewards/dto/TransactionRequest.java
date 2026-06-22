package com.retailer.rewards.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Request payload for recording a new transaction for a customer.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Payload to record a purchase transaction for a customer")
public class TransactionRequest {

    @NotNull(message = "Customer id must not be null")
    @Positive(message = "Customer id must be a positive number")
    @Schema(description = "Identifier of the customer who made the purchase", example = "1")
    private Long customerId;

    @NotNull(message = "Transaction amount must not be null")
    @DecimalMin(value = "0.0", inclusive = true, message = "Transaction amount must not be negative")
    @Digits(integer = 8, fraction = 2, message = "Transaction amount must have at most 2 decimal places")
    @Schema(description = "Dollar amount of the purchase", example = "120.00")
    private BigDecimal amount;

    @NotNull(message = "Transaction date must not be null")
    @PastOrPresent(message = "Transaction date must not be in the future")
    @Schema(description = "Date the purchase was made (yyyy-MM-dd)", example = "2026-04-15")
    private LocalDate transactionDate;
}
