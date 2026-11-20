
package com.coworkhub.presentation.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.coworkhub.business.service.MemberService;
import com.coworkhub.business.service.MembershipPlanService;
import com.coworkhub.persistence.entity.Member;
import com.coworkhub.persistence.entity.MembershipPlan;
import com.coworkhub.presentation.dto.MemberMapper;
import com.coworkhub.presentation.dto.MemberRequest;
import com.coworkhub.presentation.dto.MemberResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/members")
public class MemberController {

    private final MemberService memberService;
    private final MembershipPlanService membershipPlanService;

    public MemberController(
            MemberService memberService,
            MembershipPlanService membershipPlanService) {
        this.memberService = memberService;
        this.membershipPlanService = membershipPlanService;
    }

    @GetMapping
    public List<MemberResponse> findAll() {
        return memberService.findAll()
                .stream()
                .map(MemberMapper::toResponse)
                .toList();
    }

    @GetMapping("/{id}")
    public MemberResponse findById(@PathVariable Long id) {
        Member member = memberService.findById(id);

        return MemberMapper.toResponse(member);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MemberResponse create(
            @Valid @RequestBody MemberRequest request) {

        MembershipPlan plan =
                membershipPlanService.findById(request.membershipPlanId());

        Member member = MemberMapper.toEntity(request, plan);

        Member savedMember = memberService.save(member);

        return MemberMapper.toResponse(savedMember);
    }

    @PutMapping("/{id}")
    public MemberResponse update(
            @PathVariable Long id,
            @Valid @RequestBody MemberRequest request) {

        Member member = memberService.findById(id);

        MembershipPlan plan =
                membershipPlanService.findById(request.membershipPlanId());

        member.setDocumentNumber(request.documentNumber());
        member.setFullName(request.fullName());
        member.setEmail(request.email());
        member.setStatus(request.status());
        member.setMembershipPlan(plan);

        Member updatedMember = memberService.save(member);

        return MemberMapper.toResponse(updatedMember);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        memberService.delete(id);
    }
}

