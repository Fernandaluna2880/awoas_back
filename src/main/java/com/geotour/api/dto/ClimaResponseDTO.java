package com.geotour.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

@Schema(description = "Informacion climatologica actual de un destino en Mexico")
public record ClimaResponseDTO(
        @Schema(description = "Identificador del destino consultado", example = "1")
        Long destinoId,

        @Schema(description = "Nombre del destino consultado", example = "Chichen Itza")
        String destinoNombre,

        @Schema(description = "Ciudad o estacion meteorologica usada", example = "Valladolid, Yucatan")
        String ciudadEstacion,

        @Schema(description = "Temperatura actual en grados Celsius", example = "28.4")
        Double temperatura,

        @Schema(description = "Sensacion termica en grados Celsius", example = "30.1")
        Double sensacionTermica,

        @Schema(description = "Humedad relativa en porcentaje", example = "72")
        Integer humedad,

        @Schema(description = "Velocidad del viento en metros por segundo", example = "3.1")
        Double velocidadViento,

        @Schema(description = "Descripcion del estado del tiempo", example = "nubes dispersas")
        String descripcion,

        @Schema(description = "Codigo del icono del clima", example = "02d")
        String icono,

        @Schema(description = "Momento de la consulta", example = "2026-11-25T18:30:00Z")
        Instant consultadoEn
) {
}
