package com.retailer.rewards.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.retailer.rewards.dto.TransactionRequest;
import com.retailer.rewards.dto.TransactionResponse;
import com.retailer.rewards.exception.ResourceNotFoundException;
import com.retailer.rewards.service.TransactionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * {@code @WebMvcTest} slice tests for {@link TransactionController},
 * verifying request validation and error handling.
 */
@WebMvcTest(TransactionController.class)
class TransactionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private TransactionService transactionService;

    @Test
    void recordTransaction_validRequest_returns201() throws Exception {
        TransactionRequest request = TransactionRequest.builder()
                .customerId(1L)
                .amount(new BigDecimal("120.00"))
                .transactionDate(LocalDate.of(2026, 4, 15))
                .build();

        TransactionResponse response = TransactionResponse.builder()
                .id(1L).customerId(1L).customerName("Alice Johnson")
                .amount(new BigDecimal("120.00"))
                .transactionDate(LocalDate.of(2026, 4, 15))
                .pointsEarned(90)
                .build();

        when(transactionService.recordTransaction(any())).thenReturn(response);

        mockMvc.perform(post("/api/v1/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.pointsEarned").value(90))
                .andExpect(jsonPath("$.customerName").value("Alice Johnson"));
    }

    @Test
    void recordTransaction_negativeAmount_returns400WithValidationDetails() throws Exception {
        TransactionRequest request = TransactionRequest.builder()
                .customerId(1L)
                .amount(new BigDecimal("-10.00"))
                .transactionDate(LocalDate.of(2026, 4, 15))
                .build();

        mockMvc.perform(post("/api/v1/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void recordTransaction_missingCustomerId_returns400() throws Exception {
        TransactionRequest request = TransactionRequest.builder()
                .amount(new BigDecimal("100.00"))
                .transactionDate(LocalDate.of(2026, 4, 15))
                .build();

        mockMvc.perform(post("/api/v1/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void recordTransaction_futureDate_returns400() throws Exception {
        TransactionRequest request = TransactionRequest.builder()
                .customerId(1L)
                .amount(new BigDecimal("100.00"))
                .transactionDate(LocalDate.now().plusDays(5))
                .build();

        mockMvc.perform(post("/api/v1/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void recordTransaction_unknownCustomer_returns404() throws Exception {
        TransactionRequest request = TransactionRequest.builder()
                .customerId(999L)
                .amount(new BigDecimal("100.00"))
                .transactionDate(LocalDate.of(2026, 4, 15))
                .build();

        when(transactionService.recordTransaction(any()))
                .thenThrow(new ResourceNotFoundException("Customer with id 999 not found"));

        mockMvc.perform(post("/api/v1/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }
}
