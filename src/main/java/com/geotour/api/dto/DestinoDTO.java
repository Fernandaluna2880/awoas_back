package com.geotour.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;

@Schema(description = "Datos necesarios para crear o actualizar un destino en Mexico")
public record DestinoDTO(
        @Schema(description = "Nombre del destino", example = "Chichen Itza", requiredMode = Schema.RequiredMode.REQUIRED, maxLength = 150)
        @NotBlank(message = "El nombre del destino es obligatorio")
        @Size(max = 150, message = "El nombre no puede superar los 150 caracteres")
        String nombre,

        @Schema(description = "Estado de la Republica Mexicana", example = "Yucatan", requiredMode = Schema.RequiredMode.REQUIRED, maxLength = 80)
        @NotBlank(message = "El estado de Mexico es obligatorio")
        @Size(max = 80, message = "El estado no puede superar los 80 caracteres")
        String estadoMexico,

        @Schema(description = "Ciudad o municipio", example = "Valladolid", requiredMode = Schema.RequiredMode.REQUIRED, maxLength = 120)
        @NotBlank(message = "La ciudad o municipio es obligatoria")
        @Size(max = 120, message = "La ciudad o municipio no puede superar los 120 caracteres")
        String ciudadMunicipio,

        @Schema(description = "Descripcion del destino", example = "Zona arqueologica maya declarada Patrimonio de la Humanidad", requiredMode = Schema.RequiredMode.REQUIRED, maxLength = 2000)
        @NotBlank(message = "La descripcion es obligatoria")
        @Size(max = 2000, message = "La descripcion no puede superar los 2000 caracteres")
        String descripcion,

        @Schema(description = "Categoria turistica", example = "Arqueologia", requiredMode = Schema.RequiredMode.REQUIRED, maxLength = 100)
        @NotBlank(message = "La categoria es obligatoria")
        @Size(max = 100, message = "La categoria no puede superar los 100 caracteres")
        String categoria,

        @Schema(description = "Descripcion breve de la experiencia turistica", example = "Paseo en lancha por la laguna con parada para nadar", maxLength = 500)
        @Size(max = 500, message = "La descripcion de la experiencia no puede superar los 500 caracteres")
        String descripcionExperiencia,

        @Schema(description = "Duracion estimada de la experiencia en minutos", example = "180", minimum = "15", maximum = "1440")
        @Min(value = 15, message = "La duracion de la experiencia debe ser al menos 15 minutos")
        @Max(value = 1440, message = "La duracion de la experiencia no puede superar 1440 minutos")
        Integer duracionMinutos,

        @Schema(description = "Latitud dentro de Mexico (14.5 a 32.8)", example = "20.6829", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "La latitud es obligatoria")
        @DecimalMin(value = "14.5", message = "La latitud minima de Mexico es 14.5")
        @DecimalMax(value = "32.8", message = "La latitud maxima de Mexico es 32.8")
        Double latitud,

        @Schema(description = "Longitud dentro de Mexico (-118.5 a -86.5)", example = "-88.5678", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "La longitud es obligatoria")
        @DecimalMin(value = "-118.5", message = "La longitud minima de Mexico es -118.5")
        @DecimalMax(value = "-86.5", message = "La longitud maxima de Mexico es -86.5")
        Double longitud,

        @Schema(description = "Precio base por persona", example = "850.00", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "El precio base por persona es obligatorio")
        @DecimalMin(value = "0.01", message = "El precio base debe ser mayor que cero")
        BigDecimal precioBasePorPersona,

        @Schema(description = "Capacidad maxima por horario", example = "30", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "La capacidad por horario es obligatoria")
        @Min(value = 1, message = "La capacidad por horario debe ser al menos 1")
        Integer capacidadPorHorario,

        @Schema(description = "Horarios disponibles separados por coma, formato HH:mm", example = "08:00,10:00,12:00,15:00", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Los horarios disponibles son obligatorios")
        @Size(max = 500, message = "Los horarios no pueden superar los 500 caracteres")
        String horariosDisponibles,

        @Schema(description = "URLs de imagenes del destino", example = "[\"http://localhost:8081/uploads/destinos/chichen.jpg\"]")
        List<String> imagenes,

        @Schema(description = "URL de la imagen principal", example = "http://localhost:8081/uploads/destinos/chichen.jpg")
        @Size(max = 500, message = "La imagen principal no puede superar los 500 caracteres")
        String imagenPrincipal,

        @Schema(description = "Indica si el destino esta activo", example = "true")
        Boolean activo
) {
}
