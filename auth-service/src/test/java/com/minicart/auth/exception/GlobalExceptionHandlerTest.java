package com.minicart.auth.exception;

import jakarta.servlet.http.HttpServletRequest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.http.converter.HttpMessageNotReadableException;

import java.util.List;

class GlobalExceptionHandlerTest {

	private GlobalExceptionHandler handler;
	private HttpServletRequest request;

	@BeforeEach
	void setUp() {
		handler = new GlobalExceptionHandler();

		request = mock(HttpServletRequest.class);

		when(request.getRequestURI()).thenReturn("/api/v1/auth/test");
	}

	@Test
	void handleResourceNotFound_shouldReturn404() {

		// Arrange
		ResourceNotFoundException exception = new ResourceNotFoundException("User not found");

		// Act
		ResponseEntity<ErrorResponse> response = handler.handleResourceNotFound(exception, request);

		// Assert
		assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
		assertEquals(404, response.getBody().status());
		assertEquals("Not Found", response.getBody().error());
		assertEquals("User not found", response.getBody().message());
		assertEquals("/api/v1/auth/test", response.getBody().path());
		assertNotNull(response.getBody().timestamp());
	}

	@Test
	void handleBadRequest_shouldReturn400() {

		// Arrange
		BadRequestException exception = new BadRequestException("Invalid input");

		// Act
		ResponseEntity<ErrorResponse> response = handler.handleBadRequest(exception, request);

		// Assert
		assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
		assertEquals(400, response.getBody().status());
		assertEquals("Bad Request", response.getBody().error());
		assertEquals("Invalid input", response.getBody().message());
	}

	@Test
	void handleGeneralException_shouldReturn500() {

		// Arrange
		Exception exception = new RuntimeException("Database failure");

		// Act
		ResponseEntity<ErrorResponse> response = handler.handleGeneralException(exception, request);

		// Assert
		assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());

		assertEquals(500, response.getBody().status());

		assertEquals("An unexpected error occurred", response.getBody().message());
	}

	@Test
	void handleValidationErrors_shouldReturn400() {

		// Arrange
		BindingResult bindingResult = mock(BindingResult.class);

		FieldError fieldError = new FieldError("userRequest", "email", "Email is required");

		when(bindingResult.getFieldErrors()).thenReturn(List.of(fieldError));

		MethodArgumentNotValidException exception = mock(MethodArgumentNotValidException.class);

		when(exception.getBindingResult()).thenReturn(bindingResult);

		// Act
		ResponseEntity<ErrorResponse> response = handler.handleValidationErrors(exception, request);

		// Assert
		assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
		assertEquals(400, response.getBody().status());
		assertEquals("email: Email is required", response.getBody().message());
	}

	@Test
	void handleUnauthorized_shouldReturn401() {

		UnauthorizedException exception = new UnauthorizedException("Invalid email/username or password");

		ResponseEntity<ErrorResponse> response = handler.handleUnauthorized(exception, request);

		assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
		assertEquals(401, response.getBody().status());
		assertEquals("Unauthorized", response.getBody().error());
		assertEquals("Invalid email/username or password", response.getBody().message());
		assertEquals("/api/v1/auth/test", response.getBody().path());
	}

	@Test
	void handleConflict_shouldReturn409() {

		ConflictException exception = new ConflictException("Email is already registered");

		ResponseEntity<ErrorResponse> response = handler.handleConflictException(exception, request);

		assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
		assertEquals(409, response.getBody().status());
		assertEquals("Conflict", response.getBody().error());
		assertEquals("Email is already registered", response.getBody().message());
		assertEquals("/api/v1/auth/test", response.getBody().path());
	}

	@Test
	void handleInvalidRequestBody_shouldReturn400() {

		// Arrange
		HttpMessageNotReadableException exception = mock(HttpMessageNotReadableException.class);

		// Act
		ResponseEntity<ErrorResponse> response = handler.handleInvalidRequestBody(exception, request);

		// Assert
		assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
		assertEquals(400, response.getBody().status());
		assertEquals("Invalid request body", response.getBody().message());
	}

}
