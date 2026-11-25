package com.geotour.api.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "Datos para registrar un nuevo usuario con rol ROLE_USER")
public record UsuarioDTO(
        @Schema(description = "Nombre completo del usuario", example = "Usuario Demo", requiredMode = Schema.RequiredMode.REQUIRED, minLength = 3, maxLength = 100)
        @NotBlank(message = "El nombre completo es obligatorio")
        @Size(min = 3, max = 100, message = "El nombre completo debe tener entre 3 y 100 caracteres")
        String nombreCompleto,

        @Schema(description = "Correo electronico unico del usuario", example = "usuario@geotour.mx", requiredMode = Schema.RequiredMode.REQUIRED, maxLength = 150, format = "email")
        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "El correo no tiene un formato valido")
        @Size(max = 150, message = "El correo no puede superar los 150 caracteres")
        @JsonAlias("correo")
        String email,

        @Schema(description = "Telefono de contacto", example = "5512345678", maxLength = 20)
        @Size(max = 20, message = "El telefono no puede superar los 20 caracteres")
        @Pattern(regexp = "^[0-9+\\-\\s()]{7,20}$", message = "El telefono no tiene un formato valido")
        String telefono,

        @Schema(description = "Contrasena del usuario", example = "User123!", requiredMode = Schema.RequiredMode.REQUIRED, format = "password")
        @NotBlank(message = "La contrasena es obligatoria")
        @Size(min = 8, max = 72, message = "La contrasena debe tener entre 8 y 72 caracteres")
        String password
) {
}
