
package com.minicart.product.exception;

import jakarta.servlet.http.HttpServletRequest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.http.converter.HttpMessageNotReadableException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;
    private HttpServletRequest request;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();

        request = mock(HttpServletRequest.class);

        when(request.getRequestURI())
                .thenReturn("/api/v1/products/test");
    }

    @Test
    void handleNotFound_shouldReturn404() {

        // Arrange
        ResourceNotFoundException exception =
                new ResourceNotFoundException("Product not found");

        // Act
        ResponseEntity<ErrorResponse> response =
                handler.handleNotFound(exception, request);

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals(404, response.getBody().status());
        assertEquals("Not Found", response.getBody().error());
        assertEquals("Product not found", response.getBody().message());
        assertEquals("/api/v1/products/test", response.getBody().path());
        assertNotNull(response.getBody().timestamp());
    }

    @Test
    void handleBadRequest_shouldReturn400() {

        // Arrange
        BadRequestException exception =
                new BadRequestException("Invalid product details");

        // Act
        ResponseEntity<ErrorResponse> response =
                handler.handleBadRequest(exception, request);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(400, response.getBody().status());
        assertEquals("Bad Request", response.getBody().error());
        assertEquals("Invalid product details", response.getBody().message());
    }

    @Test
    void handleValidation_shouldReturn400() {

        // Arrange
        BindingResult bindingResult = mock(BindingResult.class);

        FieldError fieldError = new FieldError(
                "productRequest",
                "name",
                "Product name is required"
        );

        when(bindingResult.getFieldErrors())
                .thenReturn(List.of(fieldError));

        MethodArgumentNotValidException exception =
                mock(MethodArgumentNotValidException.class);

        when(exception.getBindingResult())
                .thenReturn(bindingResult);

        // Act
        ResponseEntity<ErrorResponse> response =
                handler.handleValidation(exception, request);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(400, response.getBody().status());
        assertEquals(
                "name: Product name is required",
                response.getBody().message()
        );
    }

    @Test
    void handleInvalidBody_shouldReturn400() {

        // Arrange
        HttpMessageNotReadableException exception =
                mock(HttpMessageNotReadableException.class);

        // Act
        ResponseEntity<ErrorResponse> response =
                handler.handleInvalidBody(exception, request);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(400, response.getBody().status());
        assertEquals(
                "Invalid request body",
                response.getBody().message()
        );
    }

    @Test
    void handleGeneral_shouldReturn500() {

        // Arrange
        Exception exception =
                new RuntimeException("Database failure");

        // Act
        ResponseEntity<ErrorResponse> response =
                handler.handleGeneral(exception, request);

        // Assert
        assertEquals(
                HttpStatus.INTERNAL_SERVER_ERROR,
                response.getStatusCode()
        );

        assertEquals(500, response.getBody().status());

        assertEquals(
                "An unexpected error occurred",
                response.getBody().message()
        );
    }
}
