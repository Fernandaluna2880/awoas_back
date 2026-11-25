package com.geotour.api.controller;

import com.geotour.api.dto.DestinoDTO;
import com.geotour.api.dto.DestinoResponseDTO;
import com.geotour.api.dto.DisponibilidadResponseDTO;
import com.geotour.api.dto.ErrorResponseDTO;
import com.geotour.api.service.DestinoService;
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
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/destinos")
@RequiredArgsConstructor
@Tag(name = "Destinos", description = "Catalogo de destinos turisticos de Mexico")
public class DestinoController {

    private final DestinoService destinoService;

    @Operation(summary = "Listar destinos", description = "Devuelve el catalogo; admite filtros por estado, ciudad, categoria, nombre y activo.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Listado obtenido",
                    content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = DestinoResponseDTO.class)))),
            @ApiResponse(responseCode = "400", description = "Parametros de filtro invalidos",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "500", description = "Error interno",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @SecurityRequirements(value = {})
    @GetMapping
    public ResponseEntity<List<DestinoResponseDTO>> listar(
            @RequestParam(required = false) String nombre,
            @RequestParam(required = false) String estadoMexico,
            @RequestParam(required = false) String ciudadMunicipio,
            @RequestParam(required = false) String categoria,
            @RequestParam(required = false) Boolean activo
    ) {
        return ResponseEntity.ok(destinoService.listar(nombre, estadoMexico, ciudadMunicipio, categoria, activo));
    }

    @Operation(summary = "Obtener un destino por id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Destino encontrado",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = DestinoResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "Destino no encontrado",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Identificador invalido",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "500", description = "Error interno",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @SecurityRequirements(value = {})
    @GetMapping("/{id}")
    public ResponseEntity<DestinoResponseDTO> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(destinoService.obtener(id));
    }

    @Operation(summary = "Crear un destino", description = "Solo administradores.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Destino creado",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = DestinoResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Datos invalidos",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "401", description = "No autenticado",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "403", description = "Sin permisos",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "No encontrado",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "500", description = "Error interno",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @SecurityRequirement(name = "bearerAuth")
    @PostMapping
    public ResponseEntity<DestinoResponseDTO> crear(@Valid @RequestBody DestinoDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(destinoService.crear(dto));
    }

    @Operation(summary = "Actualizar un destino", description = "Solo administradores.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Destino actualizado",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = DestinoResponseDTO.class))),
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
    @PutMapping("/{id}")
    public ResponseEntity<DestinoResponseDTO> actualizar(@PathVariable Long id, @Valid @RequestBody DestinoDTO dto) {
        return ResponseEntity.ok(destinoService.actualizar(id, dto));
    }

    @Operation(summary = "Eliminar un destino", description = "Solo administradores.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Destino eliminado"),
            @ApiResponse(responseCode = "400", description = "El destino tiene reservas o resenas asociadas",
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
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        destinoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Subir imagenes de un destino", description = "Sube una o varias imagenes (jpg, jpeg, png, webp; maximo 5 MB cada una). Solo administradores.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Imagenes agregadas",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = DestinoResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Archivos invalidos",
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
    @PostMapping(value = "/{id}/imagenes", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<DestinoResponseDTO> subirImagenes(
            @PathVariable Long id,
            @Parameter(description = "Archivos de imagen") @RequestParam("imagenes") MultipartFile[] imagenes
    ) {
        return ResponseEntity.ok(destinoService.subirImagenes(id, imagenes));
    }

    @Operation(summary = "Consultar disponibilidad", description = "Devuelve el cupo libre por horario para la fecha indicada.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Disponibilidad obtenida",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = DisponibilidadResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Fecha invalida",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "Destino no encontrado",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "500", description = "Error interno",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @SecurityRequirements(value = {})
    @GetMapping("/{id}/disponibilidad")
    public ResponseEntity<DisponibilidadResponseDTO> disponibilidad(
            @PathVariable Long id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha
    ) {
        return ResponseEntity.ok(destinoService.obtenerDisponibilidad(id, fecha));
    }
}
