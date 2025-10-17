package com.example.bankcards.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.time.Instant;
import java.util.Date;

@Component
public class JwtTokenProvider {

	private final String issuer;
	private final Key signingKey;
	private final long expirationMinutes;

	public JwtTokenProvider(
			@Value("${jwt.issuer}") String issuer,
			@Value("${jwt.secret}") String secret,
			@Value("${jwt.expiration-minutes}") long expirationMinutes
	) {
		this.issuer = issuer;
		// Accept plain string or base64; if base64 fails, fall back to bytes
		Key key;
		try {
			byte[] keyBytes = Decoders.BASE64.decode(secret);
			key = Keys.hmacShaKeyFor(keyBytes);
		} catch (IllegalArgumentException e) {
			key = Keys.hmacShaKeyFor(secret.getBytes());
		}
		this.signingKey = key;
		this.expirationMinutes = expirationMinutes;
	}

	public String generateToken(String username, String role) {
		Instant now = Instant.now();
		Instant exp = now.plusSeconds(expirationMinutes * 60);
		return Jwts.builder()
				.setSubject(username)
				.setIssuer(issuer)
				.claim("role", role)
				.setIssuedAt(Date.from(now))
				.setExpiration(Date.from(exp))
				.signWith(signingKey, SignatureAlgorithm.HS256)
				.compact();
	}

	public String getUsername(String token) {
		return Jwts.parserBuilder().setSigningKey(signingKey).build()
				.parseClaimsJws(token).getBody().getSubject();
	}

	public String getRole(String token) {
		Object role = Jwts.parserBuilder().setSigningKey(signingKey).build()
				.parseClaimsJws(token).getBody().get("role");
		return role == null ? null : role.toString();
	}
}


