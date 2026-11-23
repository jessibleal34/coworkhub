
package com.coworkhub.presentation.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.coworkhub.business.service.AuthResult;
import com.coworkhub.business.service.AuthService;
import com.coworkhub.presentation.dto.AuthRequest;
import com.coworkhub.presentation.dto.AuthResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody AuthRequest request) {

        AuthResult result = authService.login(
                request.username(),
                request.password()
        );

        AuthResponse response = new AuthResponse(
                result.token(),
                "Bearer",
                result.username(),
                result.role()
        );

        return ResponseEntity.ok(response);
    }
}

