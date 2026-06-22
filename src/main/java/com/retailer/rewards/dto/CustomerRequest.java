package com.retailer.rewards.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request payload for creating a new customer.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Payload to register a new customer in the rewards program")
public class CustomerRequest {

    @NotBlank(message = "Customer name must not be blank")
    @Size(max = 100, message = "Customer name must not exceed 100 characters")
    @Schema(description = "Full name of the customer", example = "Alice Johnson")
    private String name;

    @Email(message = "Email must be a valid email address")
    @Size(max = 150, message = "Email must not exceed 150 characters")
    @Schema(description = "Email address of the customer", example = "alice.johnson@example.com")
    private String email;
}
