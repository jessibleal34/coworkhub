
package com.coworkhub.persistence.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.coworkhub.persistence.entity.Member;

public interface MemberRepository extends JpaRepository<Member, Long> {
    boolean existsByMembershipPlan_Id(Long planId);
    Optional<Member> findByUserAccount_Username(String username);

}