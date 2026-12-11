package com.project.mostrador_api.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.UUID;

@Service
public class JwtService {

    private final SecretKey signingKey;
    private final long expirationMs;

    public JwtService(@Value("${jwt.secret}") String secret, @Value("${jwt.expiration-ms}") long expirationMs)
    {
        this.signingKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expirationMs = expirationMs;
    }

    public String generateToken(String username, UUID tiendaId)
    {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + expirationMs);

        return Jwts.builder()
                .subject(username)
                .claim("tiendaId", tiendaId.toString())
                .issuedAt(now)
                .expiration(expiry)
                .signWith(signingKey)
                .compact();
    }

    public Claims extractAllClaims(String token)
    {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public String extractUsername(String token)
    {
        return extractAllClaims(token).getSubject();
    }

    public UUID extractTiendaId(String token)
    {
        String tiendaIdStr = extractAllClaims(token).get("tiendaId", String.class);
        return tiendaIdStr != null ? UUID.fromString(tiendaIdStr) : null;
    }

//    public String extractRol(String token)
//    {
//        return extractAllClaims(token).get("rol", String.class);
//    }

    public boolean isTokenExpired(String token)
    {
        Date expiration = extractAllClaims(token).getExpiration();
        return expiration.before(new Date());
    }

    public boolean isTokenValid(String token, String expectedUsername)
    {
        try
        {
            String username = extractUsername(token);
            return username != null && username.equals(expectedUsername) && !isTokenExpired(token);
        }
        catch (Exception ex)
        {
            return false;
        }
    }
}
