
package com.coworkhub.presentation.controller;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.coworkhub.business.service.AuthService;
import com.coworkhub.business.service.AuthResult;
import com.coworkhub.persistence.entity.Member;
import com.coworkhub.persistence.entity.UserAccount;
import com.coworkhub.persistence.repository.UserAccountRepository;
import com.coworkhub.presentation.dto.AuthRequest;
import com.coworkhub.presentation.dto.AuthResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final UserAccountRepository userAccountRepository;

    public AuthController(
            AuthService authService,
            UserAccountRepository userAccountRepository) {
        this.authService = authService;
        this.userAccountRepository = userAccountRepository;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody AuthRequest request) {

        AuthResult result = authService.login(
                request.username(),
                request.password()
        );

        return ResponseEntity.ok(
                new AuthResponse(
                        result.token(),
                        "Bearer",
                        result.username(),
                        result.role()
                )
        );
    }

    @GetMapping("/perfil")
    @Transactional(readOnly = true)
    public ResponseEntity<Map<String, Object>> perfil(
            Authentication authentication) {

        UserAccount userAccount = userAccountRepository
                .findByUsername(authentication.getName())
                .orElseThrow();

        Member member = userAccount.getMember();

        Map<String, Object> perfil = new LinkedHashMap<>();

        perfil.put("username", authentication.getName());

        perfil.put(
                "role",
                authentication.getAuthorities()
                        .stream()
                        .findFirst()
                        .map(GrantedAuthority::getAuthority)
                        .orElse("")
                        .replace("ROLE_", "")
        );

        perfil.put(
                "miembroId",
                member != null ? member.getId() : null
        );

        return ResponseEntity.ok(perfil);
    }
}


