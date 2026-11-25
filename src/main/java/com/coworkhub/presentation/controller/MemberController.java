
package com.coworkhub.presentation.controller;

import java.time.YearMonth;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.coworkhub.business.service.BookingService;
import com.coworkhub.business.service.MemberService;
import com.coworkhub.business.service.MembershipPlanService;
import com.coworkhub.persistence.entity.Member;
import com.coworkhub.persistence.entity.MembershipPlan;
import com.coworkhub.presentation.dto.MemberMapper;
import com.coworkhub.presentation.dto.MemberRequest;
import com.coworkhub.presentation.dto.MemberResponse;
import com.coworkhub.presentation.dto.MonthlyConsumptionResponse;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.userdetails.UserDetails;

import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.security.core.annotation.AuthenticationPrincipal;



@Tag(
    name = "Miembros",
    description = "Gestión de miembros, planes de membresía y consumo mensual de CoWorkHub"
)
@RestController
@RequestMapping("/api/members")
public class MemberController {

    private final MemberService memberService;
private final MembershipPlanService membershipPlanService;
private final BookingService bookingService;

public MemberController(
        MemberService memberService,
        MembershipPlanService membershipPlanService,
        BookingService bookingService) {

    this.memberService = memberService;
    this.membershipPlanService = membershipPlanService;
    this.bookingService = bookingService;
}


@Operation(
    summary = "Consultar todos los miembros",
    description = "Obtiene el listado de miembros registrados en CoWorkHub."
)

    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST', 'MEMBER')")

    @GetMapping
    public List<MemberResponse> findAll() {
        return memberService.findAll()
                .stream()
                .map(MemberMapper::toResponse)
                .toList();
    }


    @Operation(
    summary = "Consultar miembro por ID",
    description = "Busca un miembro específico mediante su identificador."
)
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST', 'MEMBER')")
    @GetMapping("/{id}")
    public MemberResponse findById(@PathVariable Long id) {
        Member member = memberService.findById(id);

        return MemberMapper.toResponse(member);
    }




    @Operation(
    summary = "Registrar miembro",
    description = "Registra un nuevo miembro con sus datos personales y el plan de membresía asignado."
)
    @PreAuthorize("hasRole('ADMIN')")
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


    @Operation(
    summary = "Actualizar miembro",
    description = "Modifica los datos personales, estado y plan de membresía de un miembro existente."
)
    @PreAuthorize("hasRole('ADMIN')")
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



    @Operation(
    summary = "Consultar consumo mensual",
    description = "Consulta las horas utilizadas por un miembro durante un mes específico, identificado mediante el parámetro mes en formato yyyy-MM. Los miembros solo pueden consultar su propio consumo."
)
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        memberService.delete(id);
    }
    @GetMapping("/{id}/consumo")
@PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST', 'MEMBER')")
public MonthlyConsumptionResponse getConsumption(
        @PathVariable Long id,
        @RequestParam YearMonth mes,
        @AuthenticationPrincipal UserDetails userDetails) {

    boolean isMember = userDetails.getAuthorities().stream()
            .anyMatch(a -> a.getAuthority().equals("ROLE_MEMBER"));

    if (isMember) {
        var member = memberService.findById(id);

        if (member.getUserAccount() == null ||
                !member.getUserAccount().getUsername()
                        .equals(userDetails.getUsername())) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "You can only view your own consumption");
        }
    }

    return bookingService.getMonthlyConsumption(id, mes);
}
}

