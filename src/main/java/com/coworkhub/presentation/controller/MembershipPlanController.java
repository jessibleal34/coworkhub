

package com.coworkhub.presentation.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.coworkhub.business.service.MembershipPlanService;
import com.coworkhub.persistence.entity.MembershipPlan;
import com.coworkhub.presentation.dto.MembershipPlanMapper;
import com.coworkhub.presentation.dto.MembershipPlanRequest;
import com.coworkhub.presentation.dto.MembershipPlanResponse;
import org.springframework.security.access.prepost.PreAuthorize;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/membership-plans")
public class MembershipPlanController {

    private final MembershipPlanService membershipPlanService;

    public MembershipPlanController(
            MembershipPlanService membershipPlanService) {
        this.membershipPlanService = membershipPlanService;
    }
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST', 'MEMBER')")
    @GetMapping
    public List<MembershipPlanResponse> findAll() {
        return membershipPlanService.findAll()
                .stream()
                .map(MembershipPlanMapper::toResponse)
                .toList();
    }
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST', 'MEMBER')")
    @GetMapping("/{id}")
    public MembershipPlanResponse findById(@PathVariable Long id) {
        MembershipPlan plan = membershipPlanService.findById(id);

        return MembershipPlanMapper.toResponse(plan);
    }
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MembershipPlanResponse create(
            @Valid @RequestBody MembershipPlanRequest request) {

        MembershipPlan plan = MembershipPlanMapper.toEntity(request);

        MembershipPlan savedPlan = membershipPlanService.save(plan);

        return MembershipPlanMapper.toResponse(savedPlan);
    }
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public MembershipPlanResponse update(
            @PathVariable Long id,
            @Valid @RequestBody MembershipPlanRequest request) {

        MembershipPlan plan = membershipPlanService.findById(id);

        plan.setName(request.name());
        plan.setIncludedHoursPerMonth(request.includedHoursPerMonth());
        plan.setOverageDiscount(request.overageDiscount());
        plan.setMaxActiveBookings(request.maxActiveBookings());

        MembershipPlan updatedPlan = membershipPlanService.save(plan);

        return MembershipPlanMapper.toResponse(updatedPlan);
    }
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        membershipPlanService.delete(id);
    }
}
