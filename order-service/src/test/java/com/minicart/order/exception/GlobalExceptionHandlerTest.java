package com.minicart.order.exception;

import jakarta.servlet.http.HttpServletRequest;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;
    private HttpServletRequest request;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();

        request = mock(HttpServletRequest.class);
        when(request.getRequestURI()).thenReturn("/api/v1/orders/test");
    }

    @Test
    void handleNotFound_shouldReturn404() {
        ResourceNotFoundException exception =
                new ResourceNotFoundException("Order not found");

        ResponseEntity<ErrorResponse> response =
                handler.handleNotFound(exception, request);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Order not found", response.getBody().message());
        assertEquals("/api/v1/orders/test", response.getBody().path());
    }

    @Test
    void handleBadRequest_shouldReturn400() {
        BadRequestException exception =
                new BadRequestException("Invalid order request");

        ResponseEntity<ErrorResponse> response =
                handler.handleBadRequest(exception, request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Invalid order request", response.getBody().message());
    }

    @Test
    void handleValidation_shouldReturn400() {
        BindingResult bindingResult = mock(BindingResult.class);

        FieldError fieldError = new FieldError(
                "orderRequest",
                "quantity",
                "Quantity must be greater than zero"
        );

        when(bindingResult.getFieldErrors()).thenReturn(List.of(fieldError));

        MethodArgumentNotValidException exception =
                mock(MethodArgumentNotValidException.class);

        when(exception.getBindingResult()).thenReturn(bindingResult);

        ResponseEntity<ErrorResponse> response =
                handler.handleValidation(exception, request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(
                "quantity: Quantity must be greater than zero",
                response.getBody().message()
        );
    }

    @Test
    void handleInvalidBody_shouldReturn400() {
        HttpMessageNotReadableException exception =
                mock(HttpMessageNotReadableException.class);

        ResponseEntity<ErrorResponse> response =
                handler.handleInvalidBody(exception, request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Invalid request body", response.getBody().message());
    }

    @Test
    void handleGeneral_shouldReturn500() {
        Exception exception = new RuntimeException("Database unavailable");

        ResponseEntity<ErrorResponse> response =
                handler.handleGeneral(exception, request);

        assertEquals(
                HttpStatus.INTERNAL_SERVER_ERROR,
                response.getStatusCode()
        );
        assertEquals(
                "An unexpected error occurred",
                response.getBody().message()
        );
    }
}
