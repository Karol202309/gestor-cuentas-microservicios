package com.company.customer.infrastructure.error;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Standard error response returned by the API")
public class ApiError {

    @Schema(description = "Timestamp when the error occurred",
            example = "2026-01-15T10:30:00")
    private LocalDateTime timestamp;

    @Schema(description = "Error message describing what went wrong",
            example = "Customer not found with ID: 123")
    private String message;

    @Schema(description = "Additional details about the error",
            example = "uri=/api/v1/customers/123")
    private String details;
}
