package com.coworkhub.presentation.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.coworkhub.business.service.LocationService;
import com.coworkhub.persistence.entity.Location;
import com.coworkhub.presentation.dto.LocationMapper;
import com.coworkhub.presentation.dto.LocationRequest;
import com.coworkhub.presentation.dto.LocationResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@Tag(
    name = "Sedes",
    description = "Gestión de las sedes de CoWorkHub"
)

@RestController
@RequestMapping("/api/locations")
public class LocationController {

    private final LocationService locationService;

    public LocationController(LocationService locationService) {
        this.locationService = locationService;
    } 
    


    @ApiResponses(value = {
    @ApiResponse(
        responseCode = "200",
        description = "Sede encontrada correctamente"
    ),
    @ApiResponse(
        responseCode = "401",
        description = "Usuario no autenticado"
    ),
    @ApiResponse(
        responseCode = "403",
        description = "Usuario sin permisos"
    ),
    @ApiResponse(
        responseCode = "404",
        description = "La sede solicitada no existe"
    )
})
    @Operation(
    summary = "Consultar todas las sedes",
    description = "Obtiene todas las sedes registradas en CoWorkHub."
                )
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST', 'MEMBER')")
    @GetMapping
    public List<LocationResponse> findAll() {
        return locationService.findAll()
                .stream()
                .map(LocationMapper::toResponse)
                .toList();
    }

   

    @Operation(
    summary = "Consultar sede por ID",
    description = "Busca una sede específica mediante su identificador."
)    
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST', 'MEMBER')")
    @GetMapping("/{id}")
    public LocationResponse findById(@PathVariable Long id) {
        Location location = locationService.findById(id);
        return LocationMapper.toResponse(location);
    }

    @Operation(
    summary = "Registrar sede",
    description = "Permite registrar una nueva sede con nombre, ciudad, dirección y horarios."
)

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LocationResponse create(@Valid @RequestBody LocationRequest request) {
        Location location = LocationMapper.toEntity(request);
        Location savedLocation = locationService.save(location);

        return LocationMapper.toResponse(savedLocation);
    }

     @Operation(
    summary = "Actualizar sede",
    description = "Permite modificar los datos de una sede existente."
)

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public LocationResponse update(
            @PathVariable Long id,
            @Valid @RequestBody LocationRequest request) {

        Location location = locationService.findById(id);

        location.setName(request.name());
        location.setCity(request.city());
        location.setAddress(request.address());
        location.setOpeningTime(request.openingTime());
        location.setClosingTime(request.closingTime());

        Location updatedLocation = locationService.save(location);

        return LocationMapper.toResponse(updatedLocation);
    }


    @Operation(
    summary = "Eliminar sede",
    description = "Elimina una sede registrada en el sistema."
)
    
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        locationService.findById(id);
        locationService.delete(id);
    }
}
