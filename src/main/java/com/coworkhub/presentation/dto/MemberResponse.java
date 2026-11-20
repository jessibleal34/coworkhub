
package com.coworkhub.presentation.dto;

import com.coworkhub.persistence.entity.MemberStatus;

public record MemberResponse(
    Long id,
    String documentNumber,
    String fullName,
    String email,
    MemberStatus status,
    Long membershipPlanId
) {}

