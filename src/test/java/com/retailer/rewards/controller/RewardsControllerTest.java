package com.retailer.rewards.controller;

import com.retailer.rewards.dto.CustomerRewardSummary;
import com.retailer.rewards.dto.MonthlyPoints;
import com.retailer.rewards.exception.InvalidDateRangeException;
import com.retailer.rewards.exception.ResourceNotFoundException;
import com.retailer.rewards.service.RewardsService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.YearMonth;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * {@code @WebMvcTest} slice tests for {@link RewardsController}, verifying
 * REST contract, status codes, and JSON shape without booting the full
 * application context.
 */
@WebMvcTest(RewardsController.class)
class RewardsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private RewardsService rewardsService;

    @Test
    void getRewardsForCustomerId_existingCustomer_returns200WithSummary() throws Exception {
        CustomerRewardSummary summary = CustomerRewardSummary.builder()
                .customerId(1L)
                .customerName("Alice Johnson")
                .monthlyPoints(List.of(
                        MonthlyPoints.builder().month(YearMonth.of(2026, 4)).points(90).build(),
                        MonthlyPoints.builder().month(YearMonth.of(2026, 5)).points(275).build()))
                .totalPoints(365)
                .build();

        when(rewardsService.getRewardsForCustomerId(eq(1L), isNull(), isNull())).thenReturn(summary);

        mockMvc.perform(get("/api/v1/rewards/customer/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerId").value(1))
                .andExpect(jsonPath("$.customerName").value("Alice Johnson"))
                .andExpect(jsonPath("$.totalPoints").value(365))
                .andExpect(jsonPath("$.monthlyPoints[0].month").value("2026-04"))
                .andExpect(jsonPath("$.monthlyPoints[0].points").value(90));
    }

    @Test
    void getRewardsForCustomerId_unknownCustomer_returns404() throws Exception {
        when(rewardsService.getRewardsForCustomerId(eq(99L), isNull(), isNull()))
                .thenThrow(new ResourceNotFoundException("Customer with id 99 not found"));

        mockMvc.perform(get("/api/v1/rewards/customer/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Customer with id 99 not found"));
    }

    @Test
    void getRewardsForCustomerId_withDateRange_passesDatesToService() throws Exception {
        CustomerRewardSummary summary = CustomerRewardSummary.builder()
                .customerId(1L).customerName("Alice Johnson")
                .monthlyPoints(List.of()).totalPoints(0).build();
        when(rewardsService.getRewardsForCustomerId(eq(1L), any(), any())).thenReturn(summary);

        mockMvc.perform(get("/api/v1/rewards/customer/1")
                        .param("startDate", "2026-04-01")
                        .param("endDate", "2026-06-30"))
                .andExpect(status().isOk());
    }

    @Test
    void getRewardsForCustomerId_invalidDateRange_returns400() throws Exception {
        when(rewardsService.getRewardsForCustomerId(eq(1L), any(), any()))
                .thenThrow(new InvalidDateRangeException("startDate must not be after endDate"));

        mockMvc.perform(get("/api/v1/rewards/customer/1")
                        .param("startDate", "2026-06-01")
                        .param("endDate", "2026-04-01"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getRewardsForCustomerName_existingName_returns200() throws Exception {
        CustomerRewardSummary summary = CustomerRewardSummary.builder()
                .customerId(2L).customerName("Bob Smith")
                .monthlyPoints(List.of()).totalPoints(40).build();
        when(rewardsService.getRewardsForCustomerName(eq("Bob Smith"), isNull(), isNull()))
                .thenReturn(summary);

        mockMvc.perform(get("/api/v1/rewards/customer").param("name", "Bob Smith"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerName").value("Bob Smith"))
                .andExpect(jsonPath("$.totalPoints").value(40));
    }

    @Test
    void getRewardsForAllCustomers_returns200WithList() throws Exception {
        CustomerRewardSummary s1 = CustomerRewardSummary.builder()
                .customerId(1L).customerName("Alice Johnson").monthlyPoints(List.of()).totalPoints(90).build();
        CustomerRewardSummary s2 = CustomerRewardSummary.builder()
                .customerId(2L).customerName("Bob Smith").monthlyPoints(List.of()).totalPoints(30).build();

        when(rewardsService.getRewardsForAllCustomers(isNull(), isNull())).thenReturn(List.of(s1, s2));

        mockMvc.perform(get("/api/v1/rewards"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].customerName").value("Alice Johnson"))
                .andExpect(jsonPath("$[1].customerName").value("Bob Smith"));
    }
}
