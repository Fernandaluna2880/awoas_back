package com.geotour.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Codigos de recuperacion de un solo uso generados al activar 2FA")
public record TwoFactorRecoveryCodesDTO(
        @Schema(description = "Codigos en texto plano. Se muestran una sola vez.")
        List<String> codes
) {
}
