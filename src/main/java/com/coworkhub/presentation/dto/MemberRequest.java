

package com.coworkhub.presentation.dto;

import com.coworkhub.persistence.entity.MemberStatus;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record MemberRequest(

    @NotBlank(message = "Document number is required")
    String documentNumber,

    @NotBlank(message = "Full name is required")
    String fullName,

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    String email,

    @NotNull(message = "Member status is required")
    MemberStatus status,

    @NotNull(message = "Membership plan ID is required")
    Long membershipPlanId

) {}
