
package com.coworkhub.presentation.dto;

import com.coworkhub.persistence.entity.MembershipPlan;

public class MembershipPlanMapper {

    private MembershipPlanMapper() {
    }

    public static MembershipPlan toEntity(MembershipPlanRequest request) {

        MembershipPlan plan = new MembershipPlan();

        plan.setName(request.name());
        plan.setIncludedHoursPerMonth(request.includedHoursPerMonth());
        plan.setOverageDiscount(request.overageDiscount());
        plan.setMaxActiveBookings(request.maxActiveBookings());

        return plan;
    }

    public static MembershipPlanResponse toResponse(MembershipPlan plan) {

        return new MembershipPlanResponse(
                plan.getId(),
                plan.getName(),
                plan.getIncludedHoursPerMonth(),
                plan.getOverageDiscount(),
                plan.getMaxActiveBookings()
        );
    }
}

