

package com.coworkhub.presentation.dto;

import jakarta.validation.constraints.NotBlank;

public record EquipmentRequest(
    @NotBlank(message = "Equipment name is required")
    String name
) {}
