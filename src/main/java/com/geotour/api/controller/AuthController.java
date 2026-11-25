package com.geotour.api.controller;

import com.geotour.api.dto.AuthResponseDTO;
import com.geotour.api.dto.ErrorResponseDTO;
import com.geotour.api.dto.LoginDTO;
import com.geotour.api.dto.TwoFactorCodeDTO;
import com.geotour.api.dto.TwoFactorDisableDTO;
import com.geotour.api.dto.TwoFactorRecoveryCodesDTO;
import com.geotour.api.dto.TwoFactorSetupDTO;
import com.geotour.api.dto.TwoFactorVerifyDTO;
import com.geotour.api.dto.UsuarioDTO;
import com.geotour.api.service.AuthService;
import com.geotour.api.service.TwoFactorService;
import io.swagger.v3.oas.annotations.Operation;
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
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Autenticacion", description = "Registro, inicio de sesion y 2FA")
public class AuthController {

    private final AuthService authService;
    private final TwoFactorService twoFactorService;

    @Operation(summary = "Registrar usuario", description = "Crea una cuenta con rol ROLE_USER y devuelve JWT.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Usuario registrado",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = AuthResponseDTO.class))),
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
    @SecurityRequirements(value = {})
    @PostMapping("/register")
    public ResponseEntity<AuthResponseDTO> register(@Valid @RequestBody UsuarioDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(dto));
    }

    @Operation(summary = "Iniciar sesion", description = "Devuelve JWT o un challenge token si el usuario tiene 2FA activo.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Autenticacion correcta",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = AuthResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Datos invalidos",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "401", description = "Credenciales invalidas",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "403", description = "Sin permisos",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "No encontrado",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "500", description = "Error interno",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @SecurityRequirements(value = {})
    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> login(@Valid @RequestBody LoginDTO dto) {
        return ResponseEntity.ok(authService.login(dto));
    }

    @Operation(summary = "Iniciar configuracion de 2FA")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Secreto y QR generados",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = TwoFactorSetupDTO.class))),
            @ApiResponse(responseCode = "400", description = "Solicitud invalida",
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
    @PostMapping("/2fa/setup")
    public ResponseEntity<TwoFactorSetupDTO> setup2fa(@AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(twoFactorService.setup(userDetails));
    }

    @Operation(summary = "Activar 2FA", description = "Valida un TOTP y devuelve codigos de recuperacion de un solo uso.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "2FA activado",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = TwoFactorRecoveryCodesDTO.class))),
            @ApiResponse(responseCode = "400", description = "Codigo invalido",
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
    @PostMapping("/2fa/enable")
    public ResponseEntity<TwoFactorRecoveryCodesDTO> enable2fa(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody TwoFactorCodeDTO dto
    ) {
        return ResponseEntity.ok(twoFactorService.enable(userDetails, dto.code()));
    }

    @Operation(summary = "Desactivar 2FA")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "2FA desactivado"),
            @ApiResponse(responseCode = "400", description = "Contrasena incorrecta",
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
    @PostMapping("/2fa/disable")
    public ResponseEntity<Void> disable2fa(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody TwoFactorDisableDTO dto
    ) {
        twoFactorService.disable(userDetails, dto.password());
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Verificar 2FA", description = "Segunda fase del login con TOTP o codigo de recuperacion.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Autenticacion completada",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = AuthResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Codigo o challenge invalido",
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
    @SecurityRequirements(value = {})
    @PostMapping("/2fa/verify")
    public ResponseEntity<AuthResponseDTO> verify2fa(
            @RequestHeader("X-2FA-Challenge") String challengeToken,
            @Valid @RequestBody TwoFactorVerifyDTO dto
    ) {
        return ResponseEntity.ok(twoFactorService.verify(challengeToken, dto.code()));
    }
}
