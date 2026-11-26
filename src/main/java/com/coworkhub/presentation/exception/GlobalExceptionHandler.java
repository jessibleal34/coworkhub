package com.coworkhub.presentation.exception;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.stream.Collectors;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.coworkhub.business.exception.ResourceAlreadyExistsException;
import com.coworkhub.business.exception.ResourceNotFoundException;
import com.coworkhub.presentation.dto.ApiErrorResponse;

import java.util.Map;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(
    name = "Manejo de errores",
    description = "Gestión centralizada de errores y respuestas HTTP de CoWorkHub"
)

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleNotFound(
            ResourceNotFoundException exception) {

        ApiErrorResponse response = new ApiErrorResponse(
                exception.getMessage(),
                "RESOURCE_NOT_FOUND",
                LocalDateTime.now()
        );

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }


    @Operation(
    summary = "Manejar recurso no encontrado",
    description = "Devuelve HTTP 404 cuando el recurso solicitado no existe."
)
    @ExceptionHandler(MethodArgumentNotValidException.class)
public ResponseEntity<ApiErrorResponse> handleValidation(
        MethodArgumentNotValidException exception) {

    String errors = exception.getBindingResult()
            .getFieldErrors()
            .stream()
            .map(error -> error.getField() + ": " + error.getDefaultMessage())
            .collect(Collectors.joining(", "));

    ApiErrorResponse response = new ApiErrorResponse(
            errors,
            "VALIDATION_ERROR",
            LocalDateTime.now()
    );

    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
}

@Operation(
    summary = "Manejar recursos duplicados",
    description = "Devuelve HTTP 409 cuando se intenta registrar un recurso que ya existe."
)
@ExceptionHandler(ResourceAlreadyExistsException.class)
public ResponseEntity<ApiErrorResponse> handleAlreadyExists(
        ResourceAlreadyExistsException exception) {

    ApiErrorResponse error = new ApiErrorResponse(
            exception.getMessage(),
            "RESOURCE_ALREADY_EXISTS",
            LocalDateTime.now()
    );

    return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
}


@Operation(
    summary = "Manejar conflictos de base de datos",
    description = "Devuelve HTTP 409 cuando se incumple una restricción de integridad de la base de datos."
         )
@ExceptionHandler(DataIntegrityViolationException.class)
public ResponseEntity<Map<String, Object>> handleDuplicate(
        DataIntegrityViolationException ex) {

    Map<String, Object> error = new HashMap<>();
    error.put("error", "The record already exists or violates a database constraint");
    error.put("codigo", 409);
    error.put("timestamp", LocalDateTime.now());

    return ResponseEntity.status(HttpStatus.CONFLICT).body(error);

}
@ExceptionHandler(IllegalArgumentException.class)
public ResponseEntity<ApiErrorResponse> handleIllegalArgument(
        IllegalArgumentException ex) {

    ApiErrorResponse error = new ApiErrorResponse(
            ex.getMessage(),
            "BUSINESS_RULE_VIOLATION",
            LocalDateTime.now()
    );

    return ResponseEntity
            .status(HttpStatus.CONFLICT)
            .body(error);
}

}
