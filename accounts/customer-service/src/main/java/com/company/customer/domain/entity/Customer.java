package com.company.customer.domain.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@Schema(description = "Customer entity representing a customer in the system")
public class Customer extends Person {

    @Schema(description = "Customer password for authentication",
            example = "mySecurePassword123",
            required = true,
            minLength = 6)
    private String password;

    @Schema(description = "Customer account status (active/inactive)",
            example = "true",
            required = true)
    private Boolean status;
}
