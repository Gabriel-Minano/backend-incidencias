package com.springboot.app.incidentes.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

@Service
public class JwtService {

    private final SecretKey signingKey;

    private final long expiration;

    private final JwtParser parser;

    public JwtService(
            @Value("${security.jwt.secret-key}") String secretKey,
            @Value("${security.jwt.expiration}") long expiration) {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        if (keyBytes.length < 48) {
            throw new IllegalArgumentException("SECRET_KEY debe contener al menos 48 bytes aleatorios en Base64");
        }
        if (expiration <= 0) {
            throw new IllegalArgumentException("EXPIRATION debe ser mayor que cero (milisegundos)");
        }
        this.signingKey = Keys.hmacShaKeyFor(keyBytes);
        this.expiration = expiration;
        this.parser = Jwts.parser()
                .verifyWith(signingKey)
                .sig().clear().add(Jwts.SIG.HS384).and()
                .build();
    }

    public String generarToken(UserDetails userDetails) {
        Date ahora = new Date();
        return Jwts.builder()
                .subject(userDetails.getUsername())
                .issuedAt(ahora)
                .expiration(new Date(ahora.getTime() + expiration))
                .signWith(signingKey, Jwts.SIG.HS384)
                .compact();
    }

    public String extraerEmail(String token) {
        Claims claims = parser.parseSignedClaims(token).getPayload();
        if (claims.getSubject() == null || claims.getSubject().isBlank() || claims.getExpiration() == null) {
            throw new MalformedJwtException("El token no contiene el correo o la fecha de expiración");
        }
        return claims.getSubject();
    }

}
