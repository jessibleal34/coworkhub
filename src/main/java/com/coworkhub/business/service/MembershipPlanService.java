
package com.coworkhub.business.service;

import java.util.List;

import com.coworkhub.persistence.entity.MembershipPlan;

public interface MembershipPlanService {

    List<MembershipPlan> findAll();

    MembershipPlan findById(Long id);

    MembershipPlan save(MembershipPlan membershipPlan);

    void delete(Long id);
}
