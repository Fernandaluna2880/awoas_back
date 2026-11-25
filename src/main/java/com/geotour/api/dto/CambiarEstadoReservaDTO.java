package com.geotour.api.dto;

import com.geotour.api.entity.enums.EstadoReserva;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Cambio de estado de una reserva")
public record CambiarEstadoReservaDTO(
        @Schema(description = "Nuevo estado", example = "CONFIRMADA", requiredMode = Schema.RequiredMode.REQUIRED,
                allowableValues = {"PENDIENTE", "CONFIRMADA", "CANCELADA", "COMPLETADA"})
        @NotNull(message = "El estado es obligatorio")
        EstadoReserva estado
) {
}
