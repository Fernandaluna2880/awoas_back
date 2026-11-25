package com.geotour.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "Codigo TOTP de 6 digitos para confirmar la activacion de 2FA")
public record TwoFactorCodeDTO(
        @NotBlank(message = "El codigo 2FA es obligatorio")
        @Size(min = 6, max = 6, message = "El codigo 2FA debe tener 6 digitos")
        @Pattern(regexp = "\\d{6}", message = "El codigo 2FA debe tener 6 digitos")
        @Schema(description = "Codigo de 6 digitos mostrado por la app autenticadora", example = "123456")
        String code
) {
}
