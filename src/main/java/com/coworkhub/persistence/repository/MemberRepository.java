
package com.coworkhub.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.coworkhub.persistence.entity.Member;

public interface MemberRepository extends JpaRepository<Member, Long> {
    boolean existsByMembershipPlan_Id(Long planId);

}