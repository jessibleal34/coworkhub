
package com.coworkhub.presentation.dto;

import com.coworkhub.persistence.entity.Member;
import com.coworkhub.persistence.entity.MembershipPlan;

public class MemberMapper {

    private MemberMapper() {
    }

    public static Member toEntity(
            MemberRequest request,
            MembershipPlan membershipPlan) {

        Member member = new Member();

        member.setDocumentNumber(request.documentNumber());
        member.setFullName(request.fullName());
        member.setEmail(request.email());
        member.setStatus(request.status());
        member.setMembershipPlan(membershipPlan);

        return member;
    }

    public static MemberResponse toResponse(Member member) {

        return new MemberResponse(
                member.getId(),
                member.getDocumentNumber(),
                member.getFullName(),
                member.getEmail(),
                member.getStatus(),
                member.getMembershipPlan().getId()
        );
    }
}

