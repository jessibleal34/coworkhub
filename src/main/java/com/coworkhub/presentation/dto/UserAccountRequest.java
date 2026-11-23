

package com.coworkhub.presentation.dto;

import com.coworkhub.persistence.entity.Role;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UserAccountRequest(

    @NotBlank(message = "Username is required")
    String username,

    @NotBlank(message = "Password is required")
    @Size(min = 8, message = "Password must have at least 8 characters")
    String password,

    @NotNull(message = "Role is required")
    Role role,

    Long memberId

) {}


