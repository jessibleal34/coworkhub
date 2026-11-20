
package com.coworkhub.business.service;

import java.util.List;

import com.coworkhub.persistence.entity.Member;

public interface MemberService {

    List<Member> findAll();

    Member findById(Long id);

    Member save(Member member);

    void delete(Long id);
}

