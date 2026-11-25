package com.geotour.api.controller;

import com.geotour.api.dto.ClimaResponseDTO;
import com.geotour.api.dto.ErrorResponseDTO;
import com.geotour.api.service.ClimaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/destinos/{destinoId}/clima")
@RequiredArgsConstructor
@Tag(name = "Clima", description = "Clima actual de destinos en Mexico")
public class ClimaController {

    private final ClimaService climaService;

    @Operation(summary = "Consultar clima de un destino", description = "Usa OpenWeatherMap con unidades metricas e idioma espanol; si no hay API key usa Open-Meteo.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Clima obtenido",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ClimaResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Identificador invalido",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "Destino no encontrado",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "500", description = "Error de integracion o interno",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @SecurityRequirements(value = {})
    @GetMapping
    public ResponseEntity<ClimaResponseDTO> obtenerClima(@PathVariable Long destinoId) {
        return ResponseEntity.ok(climaService.obtenerClima(destinoId));
    }
}
