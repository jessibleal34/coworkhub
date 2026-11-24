
package com.coworkhub.business.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.coworkhub.business.exception.ResourceAlreadyExistsException;
import com.coworkhub.business.exception.ResourceNotFoundException;
import com.coworkhub.business.service.MembershipPlanService;
import com.coworkhub.persistence.entity.MembershipPlan;
import com.coworkhub.persistence.repository.MemberRepository;
import com.coworkhub.persistence.repository.MembershipPlanRepository;

@Service
public class MembershipPlanServiceImpl implements MembershipPlanService {

    private final MembershipPlanRepository membershipPlanRepository;
    private final MemberRepository memberRepository;

   public MembershipPlanServiceImpl(
        MembershipPlanRepository membershipPlanRepository,
        MemberRepository memberRepository) {

    this.membershipPlanRepository = membershipPlanRepository;
    this.memberRepository = memberRepository;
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
    MembershipPlan plan = findById(id);

    if (memberRepository.existsByMembershipPlan_Id(id)) {
        throw new ResourceAlreadyExistsException(
                "Cannot delete a membership plan assigned to members"
        );
    }

    membershipPlanRepository.delete(plan);
}
}