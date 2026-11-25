package com.geotour.api.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HexFormat;

@Component
public class JwtUtils {

    public static final String PURPOSE_CLAIM = "purpose";
    public static final String TWO_FACTOR_PURPOSE = "TWO_FACTOR_CHALLENGE";

    @Value("${app.jwt.secret}")
    private String secret;

    @Value("${app.jwt.expiration-ms}")
    private long expirationMs;

    @Value("${app.jwt.two-factor-challenge-ms}")
    private long twoFactorChallengeMs;

    private SecretKey signingKey;

    @PostConstruct
    void init() {
        byte[] keyBytes = HexFormat.of().parseHex(secret);

        if (keyBytes.length < 32) {
            throw new IllegalStateException(
                    "JWT_SECRET_KEY debe ser hexadecimal y representar al menos 32 bytes (64 caracteres)"
            );
        }

        this.signingKey = Keys.hmacShaKeyFor(keyBytes);
    }

    public String generateToken(UserDetails userDetails) {
        Date now = new Date();
        Date expiration = new Date(now.getTime() + expirationMs);

        return Jwts.builder()
                .subject(userDetails.getUsername())
                .claim(
                        "roles",
                        userDetails.getAuthorities()
                                .stream()
                                .map(GrantedAuthority::getAuthority)
                                .toList()
                )
                .issuedAt(now)
                .expiration(expiration)
                .signWith(signingKey, Jwts.SIG.HS256)
                .compact();
    }

    /**
     * Token temporal emitido tras la primera fase del login cuando el usuario
     * tiene 2FA activo. No sirve para consumir el API normal.
     */
    public String generateTwoFactorChallengeToken(UserDetails userDetails) {
        Date now = new Date();
        Date expiration = new Date(now.getTime() + twoFactorChallengeMs);

        return Jwts.builder()
                .subject(userDetails.getUsername())
                .claim(PURPOSE_CLAIM, TWO_FACTOR_PURPOSE)
                .issuedAt(now)
                .expiration(expiration)
                .signWith(signingKey, Jwts.SIG.HS256)
                .compact();
    }

    public String extractUsername(String token) {
        return parseClaims(token).getSubject();
    }

    public String getTokenPurpose(String token) {
        return parseClaims(token).get(PURPOSE_CLAIM, String.class);
    }

    public boolean isTwoFactorChallengeToken(String token) {
        try {
            return TWO_FACTOR_PURPOSE.equals(getTokenPurpose(token));
        } catch (JwtException | IllegalArgumentException exception) {
            return false;
        }
    }

    public boolean isTokenValid(String token) {
        try {
            Claims claims = parseClaims(token);
            return claims.getExpiration() != null && claims.getExpiration().after(new Date());
        } catch (JwtException | IllegalArgumentException exception) {
            return false;
        }
    }

    public long getExpirationSeconds() {
        return expirationMs / 1000;
    }

    private Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
