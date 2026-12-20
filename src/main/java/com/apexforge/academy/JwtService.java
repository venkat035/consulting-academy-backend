package com.apexforge.academy;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

  private final SecretKey key;
  private final long expirationMs = 24L * 60 * 60 * 1000; // 24 hours

  public JwtService(@Value("${app.jwt.secret}") String base64Secret) {
    byte[] decoded = java.util.Base64.getDecoder().decode(base64Secret);
    if (decoded.length < 32) throw new IllegalStateException("JWT_SECRET must decode to at least 32 bytes");
    this.key = Keys.hmacShaKeyFor(decoded);
  }

  public String create(String userId, String role) {
    Date now = new Date();
    Date exp = new Date(now.getTime() + expirationMs);
    return Jwts.builder()
        .subject(userId)
        .claim("role", role)
        .issuedAt(now)
        .expiration(exp)
        .signWith(key, SignatureAlgorithm.HS256)
        .compact();
  }

  public String subject(String token) {
    Claims claims = Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
    return claims.getSubject();
  }

  public boolean isValid(String token) {
    try {
      subject(token);
      return true;
    } catch (Exception e) {
      return false;
    }
  }
}
