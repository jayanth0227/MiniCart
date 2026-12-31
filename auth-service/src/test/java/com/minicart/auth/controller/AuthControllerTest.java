
package com.minicart.auth.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import com.minicart.auth.dto.request.LoginRequest;
import com.minicart.auth.dto.request.RegisterRequest;
import com.minicart.auth.dto.response.LoginResponse;
import com.minicart.auth.dto.response.RegisterResponse;
import com.minicart.auth.service.UserService;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

	@Mock
	private UserService userService;

	@InjectMocks
	private AuthController authController;

	private RegisterRequest registerRequest;
	private RegisterResponse registerResponse;

	@BeforeEach
	void setUp() {

		registerRequest = new RegisterRequest("Jayanth", "Sai", "jayanth@example.com", "jayanth123", "Password@123");

		registerResponse = new RegisterResponse(1L, "Jayanth", "Sai", "jayanth@example.com", "jayanth123",
				"User registered successfully", LocalDateTime.now());
	}

	// Registration Tests

	@Test
	void shouldRegisterUserAndReturnCreatedStatus() {

		when(userService.registerUser(registerRequest)).thenReturn(registerResponse);

		ResponseEntity<RegisterResponse> result = authController.registerUser(registerRequest);

		assertEquals(HttpStatus.CREATED, result.getStatusCode());
		assertSame(registerResponse, result.getBody());

		verify(userService).registerUser(registerRequest);
	}

	@Test
	void shouldReturnRegisterResponseFromService() {

		when(userService.registerUser(registerRequest)).thenReturn(registerResponse);

		ResponseEntity<RegisterResponse> result = authController.registerUser(registerRequest);

		assertEquals(registerResponse.id(), result.getBody().id());
		assertEquals(registerResponse.email(), result.getBody().email());
	}

	// Login Tests

	@Test
	void shouldLoginUserAndReturnOkStatus() {

		LoginRequest loginRequest = new LoginRequest("jayanth@example.com", "Password@123");

		LoginResponse loginResponse = new LoginResponse("sample-jwt-token", "Bearer", 86400000L, "Login successful");

		when(userService.loginUser(loginRequest)).thenReturn(loginResponse);

		ResponseEntity<LoginResponse> result = authController.loginUser(loginRequest);

		assertEquals(HttpStatus.OK, result.getStatusCode());
		assertSame(loginResponse, result.getBody());

		verify(userService).loginUser(loginRequest);
	}

	@Test
	void shouldReturnCurrentUserDetails() {

		UserDetails userDetails = User.withUsername("jayanth123").password("encodedPassword").authorities("ROLE_USER")
				.build();

		ResponseEntity<Map<String, String>> result = authController.getCurrentUser(userDetails);

		assertEquals(HttpStatus.OK, result.getStatusCode());
		assertEquals("jayanth123", result.getBody().get("username"));
		assertEquals("Authentication successful", result.getBody().get("message"));
	}

	@Test
	void shouldReturnCurrentUserDetailsForAdmin() {

		UserDetails userDetails = User.withUsername("admin").password("encodedPassword").authorities("ROLE_ADMIN")
				.build();

		ResponseEntity<Map<String, String>> result = authController.getCurrentUser(userDetails);

		assertEquals(HttpStatus.OK, result.getStatusCode());
		assertEquals("admin", result.getBody().get("username"));
	}

	@Test
	void shouldReturnLoginResponseFromService() {

		LoginRequest loginRequest = new LoginRequest("jayanth123", "Password@123");

		LoginResponse loginResponse = new LoginResponse("sample-jwt-token", "Bearer", 86400000L, "Login successful");

		when(userService.loginUser(loginRequest)).thenReturn(loginResponse);

		ResponseEntity<LoginResponse> result = authController.loginUser(loginRequest);

		assertEquals("Bearer", result.getBody().tokenType());
		assertEquals("Login successful", result.getBody().message());
	}
}
