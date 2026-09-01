package com.caliper.risk.auth.security;

import com.caliper.risk.auth.model.AppUser;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;

@Service
public class JwtService {

    private static final String ISSUER = "caliper";

    private final SecretKey signingKey;
    private final Duration tokenLifetime;

    public JwtService(
            @Value("${caliper.security.jwt.secret}")
            String encodedSecret,
            @Value("${caliper.security.jwt.expiration-minutes:15}")
            long expirationMinutes
    ) {
        this.signingKey = Keys.hmacShaKeyFor(
                Decoders.BASE64.decode(encodedSecret)
        );
        this.tokenLifetime = Duration.ofMinutes(expirationMinutes);
    }

    public GeneratedToken generateToken(AppUser user) {
        Instant issuedAt = Instant.now();
        Instant expiresAt = issuedAt.plus(tokenLifetime);

        String token = Jwts.builder()
                .issuer(ISSUER)
                .subject(user.getUserId().toString())
                .claim("email", user.getEmail())
                .claim("role", user.getRole())
                .issuedAt(Date.from(issuedAt))
                .expiration(Date.from(expiresAt))
                .signWith(signingKey)
                .compact();

        return new GeneratedToken(token, expiresAt);
    }

    public Claims parseAndValidate(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .requireIssuer(ISSUER)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public record GeneratedToken(
            String value,
            Instant expiresAt
    ) {
    }
}