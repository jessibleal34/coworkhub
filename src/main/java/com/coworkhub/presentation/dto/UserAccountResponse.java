
package com.coworkhub.presentation.dto;

import com.coworkhub.persistence.entity.Role;

public record UserAccountResponse(
    Long id,
    String username,
    Role role
) {}

