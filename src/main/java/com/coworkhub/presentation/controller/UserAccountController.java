
package com.coworkhub.presentation.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.coworkhub.business.exception.ResourceAlreadyExistsException;
import com.coworkhub.business.service.MemberService;
import com.coworkhub.business.service.UserAccountService;
import com.coworkhub.persistence.entity.Member;
import com.coworkhub.persistence.entity.UserAccount;
import com.coworkhub.presentation.dto.UserAccountMapper;
import com.coworkhub.presentation.dto.UserAccountRequest;
import com.coworkhub.presentation.dto.UserAccountResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;


@Tag(
    name = "Cuentas de usuario",
    description = "Administración de cuentas, credenciales y asociación de usuarios con miembros de CoWorkHub"
)

@RestController
@RequestMapping("/api/user-accounts")
public class UserAccountController {

    private final UserAccountService userAccountService;
    private final MemberService memberService;

    public UserAccountController(
            UserAccountService userAccountService,
            MemberService memberService) {
        this.userAccountService = userAccountService;
        this.memberService = memberService;
    }



    @Operation(
    summary = "Consultar todas las cuentas",
    description = "Obtiene el listado de cuentas de usuario registradas. Disponible únicamente para ADMIN."
)
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public List<UserAccountResponse> findAll() {
        return userAccountService.findAll()
                .stream()
                .map(UserAccountMapper::toResponse)
                .toList();
    }



    @Operation(
    summary = "Consultar cuenta por ID",
    description = "Busca una cuenta de usuario mediante su identificador. Disponible únicamente para ADMIN."
)

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{id}")
    public UserAccountResponse findById(@PathVariable Long id) {
        UserAccount userAccount = userAccountService.findById(id);

        return UserAccountMapper.toResponse(userAccount);
    }


    @Operation(
    summary = "Crear cuenta de usuario",
    description = """
        Registra una nueva cuenta con nombre de usuario, contraseña y rol.
        Opcionalmente permite asociarla a un miembro mediante memberId.
        Si el miembro ya tiene una cuenta asociada, la operación es rechazada.
        Disponible únicamente para ADMIN.
        """
)
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserAccountResponse create(
            @Valid @RequestBody UserAccountRequest request) {

        UserAccount userAccount = UserAccountMapper.toEntity(request);

        if (request.memberId() != null) {
            Member member = memberService.findById(request.memberId());

            if (member.getUserAccount() != null) {
                throw new ResourceAlreadyExistsException(
                        "This member already has a user account");
            }

            UserAccount savedAccount = userAccountService.save(userAccount);

            member.setUserAccount(savedAccount);
            memberService.save(member);

            return UserAccountMapper.toResponse(savedAccount);
        }

        UserAccount savedAccount = userAccountService.save(userAccount);

        return UserAccountMapper.toResponse(savedAccount);
    }
}

