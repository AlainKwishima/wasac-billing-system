package com.wasac.billing.security;

import com.wasac.billing.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Service
public class JwtService {

    @Value("${jwt.secret}")
    private String secretKey;

    @Value("${jwt.expiration}")
    private long jwtExpiration;

    public String extractSubject(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    public String generateToken(UserDetails userDetails) {
        return generateToken(new HashMap<>(), userDetails);
    }

    public String generateToken(Map<String, Object> extraClaims, UserDetails userDetails) {
        return buildToken(extraClaims, resolveTokenSubject(userDetails), jwtExpiration);
    }

    private String buildToken(Map<String, Object> extraClaims, String subject, long expiration) {
        return Jwts
                .builder()
                .claims(extraClaims)
                .subject(subject)
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(getSignInKey())
                .compact();
    }

    public boolean isTokenValid(String token, UserDetails userDetails) {
        final String subject = extractSubject(token);
        return !isTokenExpired(token)
                && (subject.equals(userDetails.getUsername()) || subject.equals(resolveTokenSubject(userDetails)));
    }

    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    private Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    private Claims extractAllClaims(String token) {
        return Jwts
                .parser()
                .verifyWith(getSignInKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    private String resolveTokenSubject(UserDetails userDetails) {
        if (userDetails instanceof User user && user.getId() != null) {
            return user.getId().toString();
        }
        return userDetails.getUsername();
    }

    private SecretKey getSignInKey() {
        byte[] keyBytes = decodeSecretKey(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    /**
     * Supports Base64-encoded secrets (production) and plain-text secrets (local dev defaults).
     */
    private static byte[] decodeSecretKey(String secret) {
        if (secret == null || secret.isBlank()) {
            throw new IllegalStateException("jwt.secret must be configured");
        }
        String trimmed = secret.trim();
        if (isLikelyBase64Secret(trimmed)) {
            try {
                return Decoders.BASE64.decode(trimmed);
            } catch (RuntimeException ignored) {
                // fall back to UTF-8 bytes for dev secrets
            }
        }
        return trimmed.getBytes(StandardCharsets.UTF_8);
    }

    private static boolean isLikelyBase64Secret(String value) {
        return value.length() >= 32
                && value.matches("^[A-Za-z0-9+/]+={0,2}$");
    }
}
