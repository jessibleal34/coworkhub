
package com.coworkhub.presentation.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.coworkhub.business.service.EquipmentService;
import com.coworkhub.persistence.entity.Equipment;
import com.coworkhub.presentation.dto.EquipmentMapper;
import com.coworkhub.presentation.dto.EquipmentRequest;
import com.coworkhub.presentation.dto.EquipmentResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

@Tag(
    name = "Equipamientos",
    description = "Gestión de los equipamientos disponibles para las salas de CoWorkHub"
)


@RestController
@RequestMapping("/api/equipment")
public class EquipmentController {

    private final EquipmentService equipmentService;

    public EquipmentController(EquipmentService equipmentService) {
        this.equipmentService = equipmentService;
    }

    @Operation(
    summary = "Consultar equipamientos",
    description = "Obtiene el listado de todos los equipamientos registrados."
)
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST', 'MEMBER')")

    @GetMapping
    public List<EquipmentResponse> findAll() {
        return equipmentService.findAll()
                .stream()
                .map(EquipmentMapper::toResponse)
                .toList();
    }

    @Operation(
    summary = "Consultar equipamiento por ID",
    description = "Busca un equipamiento específico mediante su identificador."
)

    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST', 'MEMBER')")
    @GetMapping("/{id}")
    public EquipmentResponse findById(@PathVariable Long id) {
        Equipment equipment = equipmentService.findById(id);

        return EquipmentMapper.toResponse(equipment);
    }

    @Operation(
    summary = "Registrar equipamiento",
    description = "Registra un nuevo equipamiento en el catálogo de CoWorkHub."
)
    @PreAuthorize("hasRole('ADMIN')")

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EquipmentResponse create(
            @Valid @RequestBody EquipmentRequest request) {

        Equipment equipment = EquipmentMapper.toEntity(request);

        Equipment savedEquipment = equipmentService.save(equipment);

        return EquipmentMapper.toResponse(savedEquipment);
    }


    @Operation(
    summary = "Actualizar equipamiento",
    description = "Modifica el nombre de un equipamiento existente."
)
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public EquipmentResponse update(
            @PathVariable Long id,
            @Valid @RequestBody EquipmentRequest request) {

        Equipment equipment = equipmentService.findById(id);

        equipment.setName(request.name());

        Equipment updatedEquipment = equipmentService.save(equipment);

        return EquipmentMapper.toResponse(updatedEquipment);
    }


    @Operation(
    summary = "Eliminar equipamiento",
    description = "Elimina un equipamiento del catálogo. La operación puede rechazarse si está asociado a una sala."
)
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        equipmentService.delete(id);
    }
}

