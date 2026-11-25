package com.geotour.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalTime;

@Schema(description = "Cupo disponible para un horario concreto")
public record HorarioDisponibleDTO(
        @Schema(description = "Hora de inicio", example = "10:00")
        LocalTime horaInicio,

        @Schema(description = "Capacidad maxima del horario", example = "30")
        Integer capacidad,

        @Schema(description = "Asientos ya reservados", example = "12")
        Integer reservados,

        @Schema(description = "Cupo disponible", example = "18")
        Integer cupoDisponible,

        @Schema(description = "Indica si hay cupo para el horario", example = "true")
        boolean disponible
) {
}
