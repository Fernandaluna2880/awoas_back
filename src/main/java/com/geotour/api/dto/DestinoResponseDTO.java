package com.geotour.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.util.List;

@Schema(description = "Destino turistico de Mexico devuelto por el catalogo")
public record DestinoResponseDTO(
        @Schema(description = "Identificador unico del destino", example = "1")
        Long id,

        @Schema(description = "Nombre del destino", example = "Chichen Itza")
        String nombre,

        @Schema(description = "Estado de la Republica Mexicana", example = "Yucatan")
        String estadoMexico,

        @Schema(description = "Ciudad o municipio", example = "Valladolid")
        String ciudadMunicipio,

        @Schema(description = "Descripcion del destino", example = "Zona arqueologica maya")
        String descripcion,

        @Schema(description = "Descripcion breve de lo que se realiza en la experiencia", example = "Recorrido guiado por el sitio arqueologico")
        String descripcionExperiencia,

        @Schema(description = "Duracion estimada de la experiencia en minutos", example = "180")
        Integer duracionMinutos,

        @Schema(description = "Categoria turistica", example = "Arqueologia")
        String categoria,

        @Schema(description = "Latitud", example = "20.6829")
        Double latitud,

        @Schema(description = "Longitud", example = "-88.5678")
        Double longitud,

        @Schema(description = "Precio base por persona", example = "850.00")
        BigDecimal precioBasePorPersona,

        @Schema(description = "Capacidad maxima por horario", example = "30")
        Integer capacidadPorHorario,

        @Schema(description = "Horarios disponibles separados por coma", example = "08:00,10:00,12:00,15:00")
        String horariosDisponibles,

        @Schema(description = "URLs de imagenes del destino")
        List<String> imagenes,

        @Schema(description = "URL de la imagen principal")
        String imagenPrincipal,

        @Schema(description = "Indica si el destino esta activo", example = "true")
        Boolean activo
) {
}
