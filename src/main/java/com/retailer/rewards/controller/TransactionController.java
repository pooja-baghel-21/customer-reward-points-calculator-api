package com.retailer.rewards.controller;

import com.retailer.rewards.dto.TransactionRequest;
import com.retailer.rewards.dto.TransactionResponse;
import com.retailer.rewards.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * REST controller exposing transaction recording and retrieval endpoints.
 *
 * <p>Supports query-level filtering by date range, and retrieval scoped to
 * a specific customer.</p>
 */
@RestController
@RequestMapping("/api/v1/transactions")
@RequiredArgsConstructor
@Tag(name = "Transactions", description = "Endpoints for recording and retrieving purchase transactions")
public class TransactionController {

    private final TransactionService transactionService;

    @PostMapping
    @Operation(summary = "Record a new transaction",
            description = "Records a purchase transaction for a customer and returns the points it earned.")
    @ApiResponse(responseCode = "201", description = "Transaction recorded successfully")
    @ApiResponse(responseCode = "400", description = "Validation failed")
    @ApiResponse(responseCode = "404", description = "Customer not found")
    public ResponseEntity<TransactionResponse> recordTransaction(@Valid @RequestBody TransactionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(transactionService.recordTransaction(request));
    }

    @GetMapping
    @Operation(summary = "List all transactions",
            description = "Returns all recorded transactions across all customers, " +
                    "optionally filtered by an inclusive transaction date range.")
    @ApiResponse(responseCode = "200", description = "Transactions retrieved successfully")
    @ApiResponse(responseCode = "400", description = "startDate is after endDate")
    public ResponseEntity<List<TransactionResponse>> getAllTransactions(
            @Parameter(description = "Inclusive start date filter (yyyy-MM-dd)", example = "2026-04-01")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @Parameter(description = "Inclusive end date filter (yyyy-MM-dd)", example = "2026-06-30")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
    	 return ResponseEntity.ok(transactionService.getAllTransactions(startDate, endDate));
    }

    @GetMapping("/customer/{customerId}")
    @Operation(summary = "List transactions for a customer",
            description = "Returns all transactions for the given customer id, " +
                    "optionally filtered by an inclusive transaction date range.")
    @ApiResponse(responseCode = "200", description = "Transactions retrieved successfully")
    @ApiResponse(responseCode = "400", description = "startDate is after endDate")
    @ApiResponse(responseCode = "404", description = "Customer not found")
    public ResponseEntity<List<TransactionResponse>> getTransactionsForCustomer(
            @Parameter(description = "Numeric customer identifier", example = "1")
            @PathVariable Long customerId,
            @Parameter(description = "Inclusive start date filter (yyyy-MM-dd)", example = "2026-04-01")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @Parameter(description = "Inclusive end date filter (yyyy-MM-dd)", example = "2026-06-30")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
    	 return ResponseEntity.ok(transactionService.getTransactionsForCustomer(customerId, startDate, endDate));
    }
}
