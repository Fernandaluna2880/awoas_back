package com.geotour.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Datos publicos de un usuario de la plataforma")
public record UsuarioResponseDTO(
        @Schema(description = "Identificador unico del usuario", example = "2")
        Long id,

        @Schema(description = "Nombre completo del usuario", example = "Usuario Demo")
        String nombreCompleto,

        @Schema(description = "Correo electronico del usuario", example = "usuario@geotour.mx", format = "email")
        String email,

        @Schema(description = "Telefono de contacto", example = "5512345678")
        String telefono,

        @Schema(description = "Rol asignado al usuario", example = "ROLE_USER", allowableValues = {"ROLE_USER", "ROLE_ADMIN"})
        String rol,

        @Schema(description = "Indica si el usuario tiene la autenticacion de dos factores activa", example = "false")
        boolean twoFactorEnabled
) {
}
