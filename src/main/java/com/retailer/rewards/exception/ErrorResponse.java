package com.retailer.rewards.exception;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Standardized error response body returned by the global exception
 * handler for all API errors.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Standard error response payload")
public class ErrorResponse {

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @Schema(description = "Timestamp when the error occurred", example = "2026-06-20T10:15:30")
    private LocalDateTime timestamp;

    @Schema(description = "HTTP status code", example = "404")
    private int status;

    @Schema(description = "Short error category", example = "Not Found")
    private String error;

    @Schema(description = "Human readable error message", example = "Customer with id 99 not found")
    private String message;

    @Schema(description = "Path of the request that caused the error", example = "/api/v1/customers/99")
    private String path;

    @Schema(description = "Field-level validation error details, present only for validation failures")
    private List<String> details;
}
