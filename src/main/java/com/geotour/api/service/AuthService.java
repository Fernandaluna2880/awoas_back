package com.geotour.api.service;

import com.geotour.api.dto.AuthResponseDTO;
import com.geotour.api.dto.LoginDTO;
import com.geotour.api.dto.UsuarioDTO;
import com.geotour.api.entity.Rol;
import com.geotour.api.entity.Usuario;
import com.geotour.api.entity.enums.ERol;
import com.geotour.api.exception.ConflictException;
import com.geotour.api.exception.ResourceNotFoundException;
import com.geotour.api.mapper.DtoMapper;
import com.geotour.api.repository.RolRepository;
import com.geotour.api.repository.UsuarioRepository;
import com.geotour.api.security.JwtUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;
    private final DtoMapper dtoMapper;
    private final TwoFactorService twoFactorService;

    @Transactional
    public AuthResponseDTO register(UsuarioDTO dto) {
        String email = normalizarEmail(dto.email());

        if (usuarioRepository.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("El correo ya se encuentra registrado");
        }

        Rol rol = rolRepository.findByNombre(ERol.ROLE_USER)
                .orElseGet(() -> rolRepository.save(Rol.builder().nombre(ERol.ROLE_USER).build()));

        Usuario usuario = Usuario.builder()
                .nombreCompleto(dto.nombreCompleto().trim())
                .email(email)
                .telefono(dto.telefono() == null || dto.telefono().isBlank() ? null : dto.telefono().trim())
                .password(passwordEncoder.encode(dto.password()))
                .rol(rol)
                .twoFactorEnabled(false)
                .build();

        return buildAuthResponse(usuarioRepository.save(usuario));
    }

    @Transactional(readOnly = true)
    public AuthResponseDTO login(LoginDTO dto) {
        String email = normalizarEmail(dto.email());

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, dto.password())
        );

        Usuario usuario = usuarioRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));

        if (usuario.isTwoFactorEnabled()) {
            return new AuthResponseDTO(
                    null,
                    null,
                    0,
                    dtoMapper.toUsuarioResponse(usuario),
                    true,
                    twoFactorService.createChallengeToken(usuario)
            );
        }

        return buildAuthResponse(usuario);
    }

    private AuthResponseDTO buildAuthResponse(Usuario usuario) {
        return new AuthResponseDTO(
                jwtUtils.generateToken(usuario),
                "Bearer",
                jwtUtils.getExpirationSeconds(),
                dtoMapper.toUsuarioResponse(usuario),
                false,
                null
        );
    }

    private String normalizarEmail(String email) {
        return email == null ? null : email.trim().toLowerCase(Locale.ROOT);
    }
}
