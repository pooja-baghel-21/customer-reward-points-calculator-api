package com.retailer.rewards.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.YearMonth;

/**
 * Represents the total reward points a customer earned in a single
 * calendar month.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Reward points earned by a customer in a given month")
public class MonthlyPoints {

    @JsonFormat(pattern = "yyyy-MM")
    @Schema(description = "Calendar month (yyyy-MM)", example = "2026-04")
    private YearMonth month;

    @Schema(description = "Total points earned in this month", example = "210")
    private long points;
}
