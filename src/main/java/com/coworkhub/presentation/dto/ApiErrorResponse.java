package com.coworkhub.presentation.dto;

import java.time.LocalDateTime;

public record ApiErrorResponse(
        String error,
        String codigo,
        LocalDateTime timestamp
) {
}
