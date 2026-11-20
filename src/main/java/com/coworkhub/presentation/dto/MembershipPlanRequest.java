
package com.coworkhub.presentation.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record MembershipPlanRequest(

    @NotBlank(message = "Plan name is required")
    String name,

    @NotNull(message = "Included hours are required")
    @Min(value = 0, message = "Included hours cannot be negative")
    Integer includedHoursPerMonth,

    @NotNull(message = "Overage discount is required")
    @DecimalMin("0.00")
    @DecimalMax("1.00")
    BigDecimal overageDiscount,

    @NotNull(message = "Maximum active bookings is required")
    @Min(value = 1, message = "Maximum active bookings must be at least 1")
    Integer maxActiveBookings

) {}
