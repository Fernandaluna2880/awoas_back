package com.geotour.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Schema(description = "Reserva turistica devuelta por la API")
public record ReservaResponseDTO(
        @Schema(description = "Identificador unico de la reserva", example = "25")
        Long id,

        @Schema(description = "Codigo unico de la reserva", example = "GT-MX-2026-0007")
        String codigoReserva,

        @Schema(description = "Identificador del usuario titular", example = "2")
        Long usuarioId,

        @Schema(description = "Correo del usuario titular", example = "usuario@geotour.mx")
        String usuarioEmail,

        @Schema(description = "Nombre del usuario titular", example = "Usuario Demo")
        String usuarioNombre,

        @Schema(description = "Identificador del destino reservado", example = "1")
        Long destinoId,

        @Schema(description = "Nombre del destino reservado", example = "Chichen Itza")
        String destinoNombre,

        @Schema(description = "Descripcion breve de la experiencia reservada")
        String descripcionExperiencia,

        @Schema(description = "Duracion estimada de la experiencia en minutos", example = "180")
        Integer duracionMinutos,

        @Schema(description = "Fecha de la reserva", example = "2026-12-15", format = "date")
        LocalDate fechaReserva,

        @Schema(description = "Hora de inicio", example = "10:00")
        LocalTime horaInicio,

        @Schema(description = "Numero de asistentes", example = "3")
        Integer numeroAsistentes,

        @Schema(description = "Precio total", example = "2550.00")
        BigDecimal precioTotal,

        @Schema(description = "Monto a reembolsar cuando la reserva se cancela con 7 dias o mas de anticipacion", example = "1785.00")
        BigDecimal montoReembolso,

        @Schema(description = "Notas especiales")
        String notasEspeciales,

        @Schema(description = "Estado de la reserva", example = "PENDIENTE", allowableValues = {"PENDIENTE", "CONFIRMADA", "CANCELADA", "COMPLETADA"})
        String estado,

        @Schema(description = "Fecha de creacion", example = "2026-11-25T10:15:30")
        LocalDateTime fechaCreacion
) {
}
