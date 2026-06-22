package com.retailer.rewards.controller;

import com.retailer.rewards.dto.CustomerRewardSummary;
import com.retailer.rewards.service.RewardsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * REST controller exposing the core rewards-points calculation feature.
 *
 * <p>Provides reward point summaries (monthly breakdown + total) for a
 * customer identified by id or name, or for all customers, optionally
 * restricted to a specific date range via query parameters.</p>
 */
@RestController
@RequestMapping("/api/v1/rewards")
@RequiredArgsConstructor
@Tag(name = "Rewards", description = "Endpoints for calculating customer reward points")
public class RewardsController {

    private final RewardsService rewardsService;

    @GetMapping
    @Operation(summary = "Get reward points for all customers",
            description = "Calculates reward points earned by every customer, broken down by calendar month " +
                    "and totaled, optionally restricted to an inclusive transaction date range.")
    @ApiResponse(responseCode = "200", description = "Reward summaries retrieved successfully")
    @ApiResponse(responseCode = "400", description = "startDate is after endDate")
    public ResponseEntity<List<CustomerRewardSummary>> getRewardsForAllCustomers(
            @Parameter(description = "Inclusive start date filter (yyyy-MM-dd)", example = "2026-04-01")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @Parameter(description = "Inclusive end date filter (yyyy-MM-dd)", example = "2026-06-30")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
    	return ResponseEntity.ok(rewardsService.getRewardsForAllCustomers(startDate, endDate));
    }

    @GetMapping("/customer/{customerId}")
    @Operation(summary = "Get reward points for a customer by id",
            description = "Calculates reward points earned by a single customer (identified by numeric id), " +
                    "broken down by calendar month and totaled, optionally restricted to a date range.")
    @ApiResponse(responseCode = "200", description = "Reward summary retrieved successfully")
    @ApiResponse(responseCode = "400", description = "startDate is after endDate")
    @ApiResponse(responseCode = "404", description = "Customer not found")
    public ResponseEntity<CustomerRewardSummary> getRewardsForCustomerId(
            @Parameter(description = "Numeric customer identifier", example = "1")
            @PathVariable Long customerId,
            @Parameter(description = "Inclusive start date filter (yyyy-MM-dd)", example = "2026-04-01")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @Parameter(description = "Inclusive end date filter (yyyy-MM-dd)", example = "2026-06-30")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
    	return ResponseEntity.ok(rewardsService.getRewardsForCustomerId(customerId, startDate, endDate));
    }

    @GetMapping("/customer")
    @Operation(summary = "Get reward points for a customer by name",
            description = "Calculates reward points earned by a single customer (identified by exact, " +
                    "case-insensitive name), broken down by calendar month and totaled, optionally " +
                    "restricted to a date range.")
    @ApiResponse(responseCode = "200", description = "Reward summary retrieved successfully")
    @ApiResponse(responseCode = "400", description = "startDate is after endDate")
    @ApiResponse(responseCode = "404", description = "Customer not found")
    public ResponseEntity<CustomerRewardSummary> getRewardsForCustomerName(
            @Parameter(description = "Customer name to search for", example = "Alice Johnson")
            @RequestParam String name,
            @Parameter(description = "Inclusive start date filter (yyyy-MM-dd)", example = "2026-04-01")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @Parameter(description = "Inclusive end date filter (yyyy-MM-dd)", example = "2026-06-30")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
    	return ResponseEntity.ok(rewardsService.getRewardsForCustomerName(name, startDate, endDate));
    }
}
