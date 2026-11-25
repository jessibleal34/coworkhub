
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
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

@Tag(
    name = "Autenticación",
    description = "Gestión del inicio de sesión y autenticación mediante tokens JWT"
)

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }
    


    @Operation(
    summary = "Iniciar sesión",
    description = """
        Autentica al usuario mediante nombre de usuario y contraseña.
        Si las credenciales son correctas, genera un token JWT
        que permite acceder a los endpoints protegidos.
        La respuesta contiene el token, el tipo de autenticación,
        el nombre de usuario y el rol asignado.
        """
)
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

