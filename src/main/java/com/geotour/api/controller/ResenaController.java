package com.geotour.api.controller;

import com.geotour.api.dto.ErrorResponseDTO;
import com.geotour.api.dto.ResenaDTO;
import com.geotour.api.dto.ResenaResponseDTO;
import com.geotour.api.service.ResenaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping({"/api/v1/destinos/{destinoId}/resenas", "/api/v1/destinos/{destinoId}/reseñas"})
@RequiredArgsConstructor
@Tag(name = "Resenas", description = "Resenas de destinos (alias /reseñas)")
public class ResenaController {

    private final ResenaService resenaService;

    @Operation(summary = "Listar resenas de un destino")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Listado obtenido",
                    content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = ResenaResponseDTO.class)))),
            @ApiResponse(responseCode = "404", description = "Destino no encontrado",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "500", description = "Error interno",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @SecurityRequirements(value = {})
    @GetMapping
    public ResponseEntity<List<ResenaResponseDTO>> listar(@PathVariable Long destinoId) {
        return ResponseEntity.ok(resenaService.listarPorDestino(destinoId));
    }

    @Operation(summary = "Crear una resena", description = "Un usuario solo puede resenar una vez cada destino. Rol ROLE_USER.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Resena creada",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ResenaResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Datos invalidos",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "401", description = "No autenticado",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "403", description = "Sin permisos",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "Destino no encontrado",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "500", description = "Error interno",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @SecurityRequirement(name = "bearerAuth")
    @PostMapping
    public ResponseEntity<ResenaResponseDTO> crear(
            @PathVariable Long destinoId,
            @Valid @RequestBody ResenaDTO dto,
            @Parameter(hidden = true) Authentication authentication
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(resenaService.crear(destinoId, dto, authentication.getName()));
    }
}
