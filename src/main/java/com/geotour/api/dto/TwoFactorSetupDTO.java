package com.geotour.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Secreto TOTP y QR para configurar la autenticacion de dos factores")
public record TwoFactorSetupDTO(
        @Schema(description = "Secreto Base32 que debe importarse en la app autenticadora")
        String secret,

        @Schema(description = "URI otpauth:// compatible con Google Authenticator, Authy, etc.")
        String otpauthUri,

        @Schema(description = "Imagen QR en formato data:image/png;base64,...")
        String qrCodeDataUri
) {
}
