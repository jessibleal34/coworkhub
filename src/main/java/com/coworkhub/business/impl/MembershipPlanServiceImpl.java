
package com.coworkhub.business.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.coworkhub.business.exception.ResourceNotFoundException;
import com.coworkhub.business.service.MembershipPlanService;
import com.coworkhub.persistence.entity.MembershipPlan;
import com.coworkhub.persistence.repository.MembershipPlanRepository;

@Service
public class MembershipPlanServiceImpl implements MembershipPlanService {

    private final MembershipPlanRepository membershipPlanRepository;

    public MembershipPlanServiceImpl(
            MembershipPlanRepository membershipPlanRepository) {
        this.membershipPlanRepository = membershipPlanRepository;
    }

    @Override
    public List<MembershipPlan> findAll() {
        return membershipPlanRepository.findAll();
    }

    @Override
    public MembershipPlan findById(Long id) {
        return membershipPlanRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Membership plan not found with id: " + id));
    }

    @Override
    public MembershipPlan save(MembershipPlan membershipPlan) {
        return membershipPlanRepository.save(membershipPlan);
    }

    @Override
    public void delete(Long id) {
        MembershipPlan membershipPlan = findById(id);
        membershipPlanRepository.delete(membershipPlan);
    }
}

