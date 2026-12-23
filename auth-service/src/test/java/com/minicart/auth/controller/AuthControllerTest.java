
package com.minicart.auth.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.minicart.auth.dto.request.RegisterRequest;
import com.minicart.auth.dto.response.RegisterResponse;
import com.minicart.auth.service.UserService;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private UserService userService;

    @InjectMocks
    private AuthController authController;

    private RegisterRequest request;
    private RegisterResponse response;

    @BeforeEach
    void setUp() {
        request = new RegisterRequest(
                "Jayanth",
                "Sai",
                "jayanth@example.com",
                "jayanth123",
                "Password@123"
        );

        response = new RegisterResponse(
                1L,
                "Jayanth",
                "Sai",
                "jayanth@example.com",
                "jayanth123",
                "User registered successfully",
                LocalDateTime.now()
        );
    }

    @Test
    void shouldRegisterUserAndReturnCreatedStatus() {

        when(userService.registerUser(request)).thenReturn(response);

        ResponseEntity<RegisterResponse> result =
                authController.registerUser(request);

        assertEquals(HttpStatus.CREATED, result.getStatusCode());
        assertSame(response, result.getBody());

        verify(userService).registerUser(request);
    }

    @Test
    void shouldReturnRegisterResponseFromService() {

        when(userService.registerUser(request)).thenReturn(response);

        ResponseEntity<RegisterResponse> result =
                authController.registerUser(request);

        assertEquals(response.id(), result.getBody().id());
        assertEquals(response.email(), result.getBody().email());
    }
}
