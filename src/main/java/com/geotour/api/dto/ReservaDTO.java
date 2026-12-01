package com.geotour.api.dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalTime;

@JsonIgnoreProperties(ignoreUnknown = true)
@Schema(description = "Datos necesarios para crear una reserva en un destino de Mexico")
public record ReservaDTO(
        @Schema(description = "Identificador del destino a reservar", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "El destino es obligatorio")
        Long destinoId,

        @Schema(description = "Fecha de la reserva, no puede ser anterior a hoy en hora de Mexico", example = "2026-12-15", requiredMode = Schema.RequiredMode.REQUIRED, format = "date")
        @NotNull(message = "La fecha de la reserva es obligatoria")
        @FutureOrPresent(message = "La fecha de la reserva no puede ser anterior a hoy")
        LocalDate fechaReserva,

        @Schema(description = "Hora de inicio, debe estar en los horarios del destino", example = "10:00", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "La hora de inicio es obligatoria")
        LocalTime horaInicio,

        @Schema(description = "Numero de asistentes", example = "3", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "El numero de asistentes es obligatorio")
        @Min(value = 1, message = "El numero de asistentes debe ser al menos 1")
        Integer numeroAsistentes,

        @Schema(description = "Notas especiales de la reserva", example = "Visita con personas de movilidad reducida", maxLength = 1000)
        @Size(max = 1000, message = "Las notas especiales no pueden superar los 1000 caracteres")
        String notasEspeciales
) {
    /**
     * Acepta el alias heredado "numeroPersonas" sin duplicar el creator property.
     * Si llegan ambos campos, prevalece "numeroAsistentes".
     */
    @JsonCreator
    public ReservaDTO(
            @JsonProperty("destinoId") Long destinoId,
            @JsonProperty("fechaReserva") LocalDate fechaReserva,
            @JsonProperty("horaInicio") LocalTime horaInicio,
            @JsonProperty("numeroAsistentes") Integer numeroAsistentes,
            @JsonProperty("numeroPersonas") Integer numeroPersonas,
            @JsonProperty("notasEspeciales") String notasEspeciales
    ) {
        this(
                destinoId,
                fechaReserva,
                horaInicio,
                numeroAsistentes != null ? numeroAsistentes : numeroPersonas,
                notasEspeciales
        );
    }
}
