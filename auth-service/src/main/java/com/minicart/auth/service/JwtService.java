package com.minicart.auth.service;

import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.minicart.auth.entity.User;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

	private final SecretKey signingKey;
	private final long expiration;

	public JwtService(@Value("${app.jwt.secret}") String secret, @Value("${app.jwt.expiration}") long expiration) {

		this.signingKey = Keys.hmacShaKeyFor(java.util.Base64.getDecoder().decode(secret));

		this.expiration = expiration;
	}

	public String generateToken(User user) {

		Date now = new Date();
		Date expiryDate = new Date(now.getTime() + expiration);

		return Jwts.builder()
				.subject(user.getUsername())
				.claim("userId", user.getId())
				.claim("email", user.getEmail())
				.claim("roles", java.util.List.of(user.getRole().name()))
				.issuedAt(now)
				.expiration(expiryDate)
				.signWith(signingKey)
				.compact();
	}

	public String extractUsername(String token) {
		return Jwts.parser().verifyWith(signingKey).build().parseSignedClaims(token).getPayload().getSubject();
	}

	public boolean isTokenValid(String token, User user) {
		try {
			String username = extractUsername(token);

			return username.equals(user.getUsername()) && !isTokenExpired(token);

		} catch (io.jsonwebtoken.JwtException | IllegalArgumentException exception) {
			return false;
		}
	}

	private boolean isTokenExpired(String token) {
		Date expirationDate = Jwts.parser().verifyWith(signingKey).build().parseSignedClaims(token).getPayload()
				.getExpiration();

		return expirationDate.before(new Date());
	}

	public boolean isTokenValid(String token, String username) {
		try {
			String tokenUsername = extractUsername(token);

			return tokenUsername.equals(username) && !isTokenExpired(token);

		} catch (io.jsonwebtoken.JwtException | IllegalArgumentException exception) {
			return false;
		}
	}

}
