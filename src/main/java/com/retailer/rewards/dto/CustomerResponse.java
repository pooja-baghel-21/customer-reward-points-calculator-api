package com.retailer.rewards.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response payload representing a customer.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Customer details")
public class CustomerResponse {

    @Schema(description = "Unique identifier of the customer", example = "1")
    private Long id;

    @Schema(description = "Full name of the customer", example = "Alice Johnson")
    private String name;

    @Schema(description = "Email address of the customer", example = "alice.johnson@example.com")
    private String email;
}
