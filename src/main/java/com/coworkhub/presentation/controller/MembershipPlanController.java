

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
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(
    name = "Planes de membresía",
    description = "Gestión de los planes, horas incluidas, descuentos y límites de reservas de CoWorkHub"
)

@RestController
@RequestMapping("/api/membership-plans")
public class MembershipPlanController {

    private final MembershipPlanService membershipPlanService;

    public MembershipPlanController(
            MembershipPlanService membershipPlanService) {
        this.membershipPlanService = membershipPlanService;
    }



    @Operation(
    summary = "Consultar todos los planes",
    description = "Obtiene el listado de planes de membresía registrados en CoWorkHub."
)
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST', 'MEMBER')")
    @GetMapping
    public List<MembershipPlanResponse> findAll() {
        return membershipPlanService.findAll()
                .stream()
                .map(MembershipPlanMapper::toResponse)
                .toList();
    }



    @Operation(
    summary = "Consultar plan por ID",
    description = "Busca un plan de membresía mediante su identificador."
)
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST', 'MEMBER')")
    @GetMapping("/{id}")
    public MembershipPlanResponse findById(@PathVariable Long id) {
        MembershipPlan plan = membershipPlanService.findById(id);

        return MembershipPlanMapper.toResponse(plan);
    }



    @Operation(
    summary = "Actualizar plan de membresía",
    description = "Modifica las características de un plan de membresía existente."
)
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MembershipPlanResponse create(
            @Valid @RequestBody MembershipPlanRequest request) {

        MembershipPlan plan = MembershipPlanMapper.toEntity(request);

        MembershipPlan savedPlan = membershipPlanService.save(plan);

        return MembershipPlanMapper.toResponse(savedPlan);
    }



    @Operation(
    summary = "Eliminar plan de membresía",
    description = "Elimina un plan de membresía. La operación puede rechazarse si existen miembros asociados."
)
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
