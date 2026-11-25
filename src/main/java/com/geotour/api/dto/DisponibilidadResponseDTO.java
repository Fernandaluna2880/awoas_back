package com.geotour.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;
import java.util.List;

@Schema(description = "Disponibilidad de un destino para una fecha")
public record DisponibilidadResponseDTO(
        @Schema(description = "Identificador del destino", example = "1")
        Long destinoId,

        @Schema(description = "Nombre del destino", example = "Chichen Itza")
        String destinoNombre,

        @Schema(description = "Fecha consultada", example = "2026-12-15")
        LocalDate fecha,

        @Schema(description = "Capacidad por horario", example = "30")
        Integer capacidadPorHorario,

        @Schema(description = "Detalle de cupo por horario")
        List<HorarioDisponibleDTO> horarios
) {
}
