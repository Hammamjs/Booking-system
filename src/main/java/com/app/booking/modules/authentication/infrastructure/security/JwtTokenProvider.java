package com.app.booking.modules.authentication.infrastructure.security;

import com.app.booking.modules.authentication.application.port.out.JwtToken;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;

@Component
public class JwtTokenProvider implements JwtToken {

    private final SecretKey secretKey;

    private final long expiration;

    private final String issuer;

    public JwtTokenProvider(JwtProperties properties) {

        String secret = properties.secret();
        
        secretKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
        expiration = properties.accessTokenExpiration();
        issuer = properties.issuer();
    }


    private Claims extractAllClaims(String token) {
        return Jwts
                .parser()
                .verifyWith(secretKey)
                .requireIssuer(issuer)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public <T> T extractClaims(String token, Function<Claims, T> claimsResolver) {
        Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }


    public String generateAccessToken(UUID userId, Map<String, Object> extraClaims) {
        Instant now = Instant.now();

        return Jwts
                .builder()
                .claims(extraClaims == null ? Map.of() : extraClaims)
                .subject(String.valueOf(userId))
                .issuer(issuer)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusMillis(expiration)))
                .signWith(secretKey)
                .compact();
    }

    @Override
    public String generateAccessToken(UUID userId) {
        return generateAccessToken(userId, Map.of());
    }

    @Override
    public String extractSubject(String token) {
        return extractClaims(token, Claims::getSubject);
    }

    public Date extractExpiration(String token) {
        return extractClaims(token, Claims::getExpiration);
    }

    @Override
    public boolean isValid(String token) {
        try {

            Claims claims = extractAllClaims(token);

            if (
                    claims.getSubject() == null
                            || claims.getSubject().isBlank()
                            || claims.getExpiration() == null
                            || !claims.getExpiration().after(new Date())
            ) {
                return false;
            }

            UUID.fromString(claims.getSubject());

            return true;

        } catch (JwtException | IllegalArgumentException ex) {
            return false;
        }
    }

}
