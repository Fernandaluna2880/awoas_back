package com.geotour.api.service;

import com.geotour.api.dto.AuthResponseDTO;
import com.geotour.api.dto.TwoFactorRecoveryCodesDTO;
import com.geotour.api.dto.TwoFactorSetupDTO;
import com.geotour.api.entity.CodigoRecuperacion2FA;
import com.geotour.api.entity.Usuario;
import com.geotour.api.exception.BadRequestException;
import com.geotour.api.exception.ConflictException;
import com.geotour.api.exception.ResourceNotFoundException;
import com.geotour.api.mapper.DtoMapper;
import com.geotour.api.repository.CodigoRecuperacionRepository;
import com.geotour.api.repository.UsuarioRepository;
import com.geotour.api.security.JwtUtils;
import dev.samstevens.totp.code.CodeGenerator;
import dev.samstevens.totp.code.CodeVerifier;
import dev.samstevens.totp.code.DefaultCodeGenerator;
import dev.samstevens.totp.code.DefaultCodeVerifier;
import dev.samstevens.totp.code.HashingAlgorithm;
import dev.samstevens.totp.exceptions.QrGenerationException;
import dev.samstevens.totp.qr.QrData;
import dev.samstevens.totp.qr.QrGenerator;
import dev.samstevens.totp.qr.ZxingPngQrGenerator;
import dev.samstevens.totp.recovery.RecoveryCodeGenerator;
import dev.samstevens.totp.secret.DefaultSecretGenerator;
import dev.samstevens.totp.secret.SecretGenerator;
import dev.samstevens.totp.time.SystemTimeProvider;
import dev.samstevens.totp.time.TimeProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;
import java.util.Locale;

import static dev.samstevens.totp.util.Utils.getDataUriForImage;

@Service
@RequiredArgsConstructor
public class TwoFactorService {

    private static final int IV_LENGTH_BYTES = 12;
    private static final int TAG_LENGTH_BITS = 128;

    private final UsuarioRepository usuarioRepository;
    private final CodigoRecuperacionRepository codigoRecuperacionRepository;
    private final PasswordEncoder passwordEncoder;
    private final DtoMapper dtoMapper;
    private final JwtUtils jwtUtils;

    private final SecretGenerator secretGenerator = new DefaultSecretGenerator();
    private final TimeProvider timeProvider = new SystemTimeProvider();
    private final CodeGenerator codeGenerator = new DefaultCodeGenerator(HashingAlgorithm.SHA1, 6);
    private final CodeVerifier codeVerifier = new DefaultCodeVerifier(codeGenerator, timeProvider);
    private final RecoveryCodeGenerator recoveryCodeGenerator = new RecoveryCodeGenerator();

    @Value("${app.two-factor.issuer}")
    private String issuer;

    @Value("${app.two-factor.encryption-key}")
    private String encryptionKey;

    @Value("${app.two-factor.recovery-codes}")
    private int recoveryCodesCount;

    /**
     * Primer paso de la configuracion: genera el secreto, lo guarda cifrado
     * todavia inactivo y devuelve el QR para escanear con la app autenticadora.
     */
    @Transactional
    public TwoFactorSetupDTO setup(UserDetails userDetails) {
        Usuario usuario = findUsuario(userDetails.getUsername());

        if (usuario.isTwoFactorEnabled()) {
            throw new ConflictException("El usuario ya tiene 2FA activo; desactivalo antes de configurarlo de nuevo");
        }

        String secret = secretGenerator.generate();
        usuario.setTwoFactorSecret(encryptSecret(secret));
        usuarioRepository.save(usuario);

        QrData qrData = new QrData.Builder()
                .label(usuario.getEmail())
                .secret(secret)
                .issuer(issuer)
                .algorithm(HashingAlgorithm.SHA1)
                .digits(6)
                .period(30)
                .build();

        QrGenerator qrGenerator = new ZxingPngQrGenerator();
        byte[] qrImage;
        try {
            qrImage = qrGenerator.generate(qrData);
        } catch (QrGenerationException exception) {
            throw new IllegalStateException("No fue posible generar el QR de 2FA", exception);
        }
        String qrDataUri = getDataUriForImage(qrImage, qrGenerator.getImageMimeType());

        return new TwoFactorSetupDTO(secret, buildOtpauthUri(usuario.getEmail(), secret), qrDataUri);
    }

    /**
     * Segundo paso: confirma un codigo TOTP real antes de activar 2FA.
     * Solo aqui se entregan los codigos de recuperacion en texto plano.
     */
    @Transactional
    public TwoFactorRecoveryCodesDTO enable(UserDetails userDetails, String code) {
        Usuario usuario = findUsuario(userDetails.getUsername());

        if (usuario.isTwoFactorEnabled()) {
            throw new ConflictException("El usuario ya tiene 2FA activo");
        }
        if (usuario.getTwoFactorSecret() == null || usuario.getTwoFactorSecret().isBlank()) {
            throw new BadRequestException("Primero debes iniciar la configuracion 2FA");
        }
        if (!codeVerifier.isValidCode(decryptSecret(usuario.getTwoFactorSecret()), code.trim())) {
            throw new BadRequestException("Codigo 2FA invalido o expirado");
        }

        usuario.setTwoFactorEnabled(true);
        usuarioRepository.save(usuario);

        codigoRecuperacionRepository.deleteAllByUsuario_Id(usuario.getId());

        String[] codes = recoveryCodeGenerator.generateCodes(recoveryCodesCount);
        Arrays.stream(codes).forEach(codePlano -> codigoRecuperacionRepository.save(
                CodigoRecuperacion2FA.builder()
                        .usuario(usuario)
                        .codigoHash(passwordEncoder.encode(normalizarCodigo(codePlano)))
                        .build()
        ));

        return new TwoFactorRecoveryCodesDTO(List.of(codes));
    }

    @Transactional
    public void disable(UserDetails userDetails, String password) {
        Usuario usuario = findUsuario(userDetails.getUsername());

        if (!passwordEncoder.matches(password, usuario.getPassword())) {
            throw new BadRequestException("La contrasena es incorrecta");
        }

        usuario.setTwoFactorEnabled(false);
        usuario.setTwoFactorSecret(null);
        usuarioRepository.save(usuario);
        codigoRecuperacionRepository.deleteAllByUsuario_Id(usuario.getId());
    }

    /**
     * Segunda fase del login: valida el challenge token y acepta un TOTP o un
     * codigo de recuperacion de un solo uso. Solo entonces emite el JWT normal.
     */
    @Transactional
    public AuthResponseDTO verify(String challengeToken, String code) {
        if (challengeToken == null || challengeToken.isBlank()
                || !jwtUtils.isTokenValid(challengeToken)
                || !jwtUtils.isTwoFactorChallengeToken(challengeToken)) {
            throw new BadRequestException("El desafio 2FA es invalido o ha expirado; inicia sesion de nuevo");
        }

        String correo = jwtUtils.extractUsername(challengeToken);
        Usuario usuario = findUsuario(correo);

        if (!usuario.isTwoFactorEnabled()) {
            throw new BadRequestException("El usuario no tiene 2FA activo");
        }

        String codigo = code == null ? "" : code.trim();
        boolean valido = false;

        if (!codigo.isBlank() && usuario.getTwoFactorSecret() != null) {
            valido = codeVerifier.isValidCode(decryptSecret(usuario.getTwoFactorSecret()), codigo);
        }

        if (!valido && !codigo.isBlank()) {
            valido = consumirCodigoRecuperacion(usuario, codigo);
        }

        if (!valido) {
            throw new BadRequestException("Codigo 2FA invalido o expirado");
        }

        return new AuthResponseDTO(
                jwtUtils.generateToken(usuario),
                "Bearer",
                jwtUtils.getExpirationSeconds(),
                dtoMapper.toUsuarioResponse(usuario),
                false,
                null
        );
    }

    public String createChallengeToken(UserDetails userDetails) {
        return jwtUtils.generateTwoFactorChallengeToken(userDetails);
    }

    private boolean consumirCodigoRecuperacion(Usuario usuario, String codigo) {
        String normalizado = normalizarCodigo(codigo);

        for (CodigoRecuperacion2FA item : codigoRecuperacionRepository
                .findByUsuario_IdAndUsadoFalse(usuario.getId())) {
            if (passwordEncoder.matches(normalizado, item.getCodigoHash())) {
                item.setUsado(true);
                codigoRecuperacionRepository.save(item);
                return true;
            }
        }

        return false;
    }

    private String normalizarCodigo(String codigo) {
        return codigo.trim().toLowerCase(Locale.ROOT);
    }

    private String buildOtpauthUri(String correo, String secret) {
        String etiqueta = URLEncoder.encode(issuer + ":" + correo, StandardCharsets.UTF_8);
        String emisor = URLEncoder.encode(issuer, StandardCharsets.UTF_8);

        return "otpauth://totp/" + etiqueta
                + "?secret=" + secret
                + "&issuer=" + emisor
                + "&algorithm=SHA1&digits=6&period=30";
    }

    private Usuario findUsuario(String correo) {
        return usuarioRepository.findByEmailIgnoreCase(correo.trim().toLowerCase(Locale.ROOT))
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));
    }

    private String encryptSecret(String secret) {
        try {
            byte[] iv = new byte[IV_LENGTH_BYTES];
            new SecureRandom().nextBytes(iv);

            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, deriveKey(), new GCMParameterSpec(TAG_LENGTH_BITS, iv));
            byte[] encrypted = cipher.doFinal(secret.getBytes(StandardCharsets.UTF_8));

            byte[] combined = new byte[iv.length + encrypted.length];
            System.arraycopy(iv, 0, combined, 0, iv.length);
            System.arraycopy(encrypted, 0, combined, iv.length, encrypted.length);

            return Base64.getEncoder().encodeToString(combined);
        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException("No fue posible cifrar el secreto 2FA", exception);
        }
    }

    private String decryptSecret(String storedSecret) {
        try {
            byte[] combined = Base64.getDecoder().decode(storedSecret);
            if (combined.length <= IV_LENGTH_BYTES) {
                throw new BadRequestException("El secreto 2FA almacenado no es valido");
            }

            byte[] iv = Arrays.copyOfRange(combined, 0, IV_LENGTH_BYTES);
            byte[] encrypted = Arrays.copyOfRange(combined, IV_LENGTH_BYTES, combined.length);

            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, deriveKey(), new GCMParameterSpec(TAG_LENGTH_BITS, iv));

            return new String(cipher.doFinal(encrypted), StandardCharsets.UTF_8);
        } catch (IllegalArgumentException | GeneralSecurityException exception) {
            throw new IllegalStateException("No fue posible descifrar el secreto 2FA", exception);
        }
    }

    private SecretKey deriveKey() throws GeneralSecurityException {
        byte[] keyBytes = MessageDigest.getInstance("SHA-256")
                .digest(encryptionKey.getBytes(StandardCharsets.UTF_8));
        return new SecretKeySpec(keyBytes, "AES");
    }
}
