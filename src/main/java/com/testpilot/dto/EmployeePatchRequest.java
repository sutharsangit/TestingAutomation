
package com.testpilot.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record EmployeePatchRequest(

        @Size(min = 1, max = 50)
        String firstName,

        @Size(min = 1, max = 50)
        String lastName,

        @Email(message = "Invalid email format")
        String email,

        @Size(min = 1, max = 50)
        String department,

        @PositiveOrZero(message = "Salary cannot be negative")
        @DecimalMax(value = "1000000000.00")
        BigDecimal salary,

        @Size(min = 1, max = 20)
        String status
) {}
