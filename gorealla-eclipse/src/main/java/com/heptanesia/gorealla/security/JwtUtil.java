package com.heptanesia.gorealla.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Component
public class JwtUtil {
    
    @Value("${security.jwt.secret}")
    private String secret;
    
    @Value("${security.jwt.expiration}")
    private Long expiration;
    
    @Value("${security.jwt.refresh-expiration}")
    private Long refreshExpiration;
    
    @Value("${security.jwt.issuer}")
    private String issuer;
    
    @Value("${app.customer.id}")
    private String customerId;
    
    @Value("${app.customer.name}")
    private String customerName;
    
    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }
    
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }
    
    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }
    
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }
    
    private Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
    
    private Boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }
    
    /**
     * Enhanced token generation with customer context
     */
    public String generateToken(String username, String userId, String role) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("role", role);
        claims.put("customerId", customerId);  // NEW: Customer context
        claims.put("customerName", customerName);  // NEW: Customer name
        return createToken(claims, username, expiration);
    }
    
    /**
     * Enhanced token generation with explicit customer context
     */
    public String generateTokenWithCustomer(String username, String userId, String role, 
                                          String customerIdParam, String customerNameParam) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("role", role);
        claims.put("customerId", customerIdParam != null ? customerIdParam : customerId);
        claims.put("customerName", customerNameParam != null ? customerNameParam : customerName);
        return createToken(claims, username, expiration);
    }
    
    public String generateRefreshToken(String username, String userId) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("tokenType", "refresh");
        claims.put("customerId", customerId);  // NEW: Customer context in refresh token
        return createToken(claims, username, refreshExpiration);
    }
    
    private String createToken(Map<String, Object> claims, String subject, Long expiration) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expiration);
        
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(subject)
                .setIssuer(issuer)
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(getSigningKey(), SignatureAlgorithm.HS512)
                .compact();
    }
    
    public Boolean validateToken(String token, String username) {
        try {
            final String tokenUsername = extractUsername(token);
            return (tokenUsername.equals(username) && !isTokenExpired(token));
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }
    
    public Boolean validateToken(String token) {
        try {
            Jwts.parserBuilder()
                    .setSigningKey(getSigningKey())
                    .build()
                    .parseClaimsJws(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }
    
    public String extractUserId(String token) {
        Claims claims = extractAllClaims(token);
        return claims.get("userId", String.class);
    }
    
    public String extractRole(String token) {
        Claims claims = extractAllClaims(token);
        return claims.get("role", String.class);
    }
    
    /**
     * NEW: Extract customer ID from token
     */
    public String extractCustomerId(String token) {
        Claims claims = extractAllClaims(token);
        return claims.get("customerId", String.class);
    }
    
    /**
     * NEW: Extract customer name from token
     */
    public String extractCustomerName(String token) {
        Claims claims = extractAllClaims(token);
        return claims.get("customerName", String.class);
    }
    
    /**
     * NEW: Validate customer context in token
     */
    public Boolean validateCustomerContext(String token) {
        try {
            String tokenCustomerId = extractCustomerId(token);
            return customerId.equals(tokenCustomerId);
        } catch (Exception e) {
            return false;
        }
    }
    
    public Long getExpirationInSeconds() {
        return expiration / 1000;
    }
    
    public String getTokenFromHeader(String authHeader) {
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7);
        }
        return null;
    }
}