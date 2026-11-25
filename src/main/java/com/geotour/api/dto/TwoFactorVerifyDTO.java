package com.geotour.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Codigo enviado en la segunda fase del login")
public record TwoFactorVerifyDTO(
        @NotBlank(message = "El codigo 2FA es obligatorio")
        @Size(max = 64, message = "El codigo 2FA es demasiado largo")
        @Schema(description = "Codigo TOTP de 6 digitos o uno de los codigos de recuperacion", example = "123456")
        String code
) {
}
