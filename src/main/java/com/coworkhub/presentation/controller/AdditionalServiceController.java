package com.coworkhub.presentation.controller;

import com.coworkhub.business.service.AdditionalServiceService;
import com.coworkhub.persistence.entity.AdditionalService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.util.List;


@Tag(
    name = "Servicios adicionales",
    description = "Gestión de servicios adicionales disponibles para las reservas de CoWorkHub"
)

@RestController
@RequestMapping("/api/additional-services")
public class AdditionalServiceController {

    private final AdditionalServiceService additionalServiceService;

    public AdditionalServiceController(
            AdditionalServiceService additionalServiceService) {
        this.additionalServiceService = additionalServiceService;
    }


    @Operation(
    summary = "Consultar servicios adicionales",
    description = "Obtiene el listado de todos los servicios adicionales registrados."
)

    @GetMapping
    public ResponseEntity<List<AdditionalService>> findAll() {
        return ResponseEntity.ok(additionalServiceService.findAll());
    }


    @Operation(
    summary = "Consultar servicio por ID",
    description = "Busca un servicio adicional mediante su identificador."
)

    @GetMapping("/{id}")
    public ResponseEntity<AdditionalService> findById(@PathVariable Long id) {
        return ResponseEntity.ok(additionalServiceService.findById(id));
    }


    @Operation(
    summary = "Registrar servicio adicional",
    description = "Registra un nuevo servicio adicional con su nombre y precio unitario. Solo ADMIN puede realizar esta operación."
)
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AdditionalService> save(
            @RequestBody AdditionalService additionalService) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(additionalServiceService.save(additionalService));
    }


    @Operation(
    summary = "Actualizar servicio adicional",
    description = "Modifica la información y el precio de un servicio adicional existente. Solo ADMIN puede realizar esta operación."
)

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AdditionalService> update(
            @PathVariable Long id,
            @RequestBody AdditionalService additionalService) {
        additionalService.setId(id);
        return ResponseEntity.ok(additionalServiceService.save(additionalService));
    }

    @Operation(
    summary = "Eliminar servicio adicional",
    description = "Elimina un servicio adicional del catálogo. La operación puede rechazarse si está asociado a reservas."
)

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        additionalServiceService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
