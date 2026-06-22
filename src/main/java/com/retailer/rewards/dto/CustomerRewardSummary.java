package com.retailer.rewards.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Aggregated reward points summary for a single customer, broken down by
 * month plus the overall total across the requested date range.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Reward points summary for a customer, broken down by month and totaled")
public class CustomerRewardSummary {

    @Schema(description = "Identifier of the customer", example = "1")
    private Long customerId;

    @Schema(description = "Name of the customer", example = "Alice Johnson")
    private String customerName;

    @Schema(description = "Points earned per calendar month")
    private List<MonthlyPoints> monthlyPoints;

    @Schema(description = "Total points earned across all months in range", example = "560")
    private long totalPoints;
}
