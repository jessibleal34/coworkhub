
package com.coworkhub.presentation.controller;

import com.coworkhub.business.service.AvailabilityService;
import com.coworkhub.presentation.dto.RoomResponse;
import com.coworkhub.presentation.dto.RoomMapper;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(
    name = "Disponibilidad",
    description = "Consulta de salas disponibles según sede, fecha, horario, capacidad y equipamientos"
)

@RestController
@RequestMapping("/api/disponibilidad")
public class AvailabilityController {

    private final AvailabilityService availabilityService;

    public AvailabilityController(
            AvailabilityService availabilityService) {
        this.availabilityService = availabilityService;
    }



    @Operation(
    summary = "Consultar salas disponibles",
    description = """
        Busca salas disponibles según los siguientes parámetros:
        - sedeId: identificador de la sede.
        - fecha: fecha de la reserva en formato yyyy-MM-dd.
        - horaInicio: hora de inicio en formato HH:mm:ss.
        - horaFin: hora de finalización en formato HH:mm:ss.
        - capacidadMinima: capacidad mínima requerida (opcional).
        - equipamientoIds: lista de identificadores de equipamientos requeridos (opcional).
        Retorna las salas que cumplen las condiciones de disponibilidad.
        """
)

    @GetMapping
    public List<RoomResponse> findAvailableRooms(
            @RequestParam Long sedeId,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fecha,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.TIME)
            LocalTime horaInicio,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.TIME)
            LocalTime horaFin,
            @RequestParam(required = false)
            Integer capacidadMinima,
            @RequestParam(required = false)
            List<Long> equipamientoIds) {

        return availabilityService.findAvailableRooms(
                sedeId,
                fecha,
                horaInicio,
                horaFin,
                capacidadMinima,
                equipamientoIds
        ).stream()
         .map(RoomMapper::toResponse)
         .toList();
    }
}

