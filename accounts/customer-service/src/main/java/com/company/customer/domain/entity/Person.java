package com.company.customer.domain.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Person entity representing basic person information")
public class Person {

    @Schema(description = "Unique identifier of the person",
            example = "1",
            accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @Schema(description = "Full name of the person",
            example = "John Doe",
            required = true,
            maxLength = 100)
    private String name;

    @Schema(description = "Gender of the person",
            example = "MALE",
            required = true,
            allowableValues = {"MALE", "FEMALE", "OTHER"})
    private String gender;

    @Schema(description = "Age of the person",
            example = "30",
            required = true,
            minimum = "18",
            maximum = "120")
    private Integer age;

    @Schema(description = "Identification number (e.g., passport, national ID)",
            example = "1234567890",
            required = true,
            maxLength = 20)
    private String identification;

    @Schema(description = "Physical address of the person",
            example = "123 Main Street, New York, NY",
            required = true,
            maxLength = 200)
    private String address;

    @Schema(description = "Contact phone number",
            example = "+1-555-1234",
            required = true,
            maxLength = 20)
    private String phone;
}
