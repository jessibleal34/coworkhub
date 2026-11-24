package com.coworkhub.presentation.dto;

import java.math.BigDecimal;

public record MonthlyConsumptionResponse(
        Long memberId,
        String month,
        BigDecimal includedHours,
        BigDecimal usedHours,
        BigDecimal remainingHours,
        BigDecimal excessHours
) {}
