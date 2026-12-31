package com.minicart.auth.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;

import javax.crypto.SecretKey;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.minicart.auth.entity.User;
import com.minicart.auth.entity.UserRole;
import com.minicart.auth.service.JwtService;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

class JwtServiceTest {

	private JwtService jwtService;
	private User user;

	private static final String SECRET = Base64.getEncoder()
			.encodeToString("01234567890123456789012345678901".getBytes(StandardCharsets.UTF_8));

	@BeforeEach
	void setUp() {

		jwtService = new JwtService(SECRET, 86400000L);

		user = new User();
		user.setId(1L);
		user.setUsername("jayanth_test");
		user.setEmail("jayanth@example.com");
		user.setRole(UserRole.USER);
	}

	@Test
	void generateTokenShouldReturnValidToken() {

		String token = jwtService.generateToken(user);

		assertNotNull(token);
		assertFalse(token.isBlank());
	}

	@Test
	void extractUsernameShouldReturnCorrectUsername() {

		String token = jwtService.generateToken(user);

		String username = jwtService.extractUsername(token);

		assertEquals("jayanth_test", username);
	}

	@Test
	void isTokenValidShouldReturnTrueForValidUser() {

		String token = jwtService.generateToken(user);

		boolean result = jwtService.isTokenValid(token, user);

		assertTrue(result);
	}

	@Test
	void isTokenValidShouldReturnTrueForCorrectUsername() {

		String token = jwtService.generateToken(user);

		boolean result = jwtService.isTokenValid(token, "jayanth_test");

		assertTrue(result);
	}

	@Test
	void isTokenValidShouldReturnFalseForDifferentUsername() {

		String token = jwtService.generateToken(user);

		boolean result = jwtService.isTokenValid(token, "unknown_user");

		assertFalse(result);
	}

	@Test
	void isTokenValidShouldReturnFalseForInvalidToken() {

		boolean result = jwtService.isTokenValid("invalid.token.value", "jayanth_test");

		assertFalse(result);
	}

	@Test
	void isTokenValidShouldReturnFalseForExpiredToken() {

		JwtService expiredJwtService = new JwtService(SECRET, -1000L);

		String token = expiredJwtService.generateToken(user);

		boolean result = expiredJwtService.isTokenValid(token, "jayanth_test");

		assertFalse(result);
	}

	@Test
	void generateTokenShouldContainUserRoleClaim() {

		String token = jwtService.generateToken(user);

		SecretKey key = Keys.hmacShaKeyFor(Base64.getDecoder().decode(SECRET));

		List<?> roles = Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload().get("roles",
				List.class);

		assertNotNull(roles);
		assertTrue(roles.contains("USER"));
	}

	@Test
	void isTokenValidShouldReturnFalseForMalformedToken() {

	    boolean result = jwtService.isTokenValid(
	            "this-is-not-a-valid-jwt",
	            "jayanth_test"
	    );

	    assertFalse(result);
	}

}
