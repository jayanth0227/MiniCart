
package com.minicart.auth.service.impl;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.minicart.auth.dto.request.RegisterRequest;
import com.minicart.auth.dto.response.RegisterResponse;
import com.minicart.auth.entity.User;
import com.minicart.auth.exception.ConflictException;
import com.minicart.auth.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserServiceImpl userService;

    private RegisterRequest createRequest() {
        return new RegisterRequest(
                "Jayanth",
                "Sai",
                "jayanth@example.com",
                "jayanth123",
                "Password@123"
        );
    }

    @Test
    void shouldRegisterUserSuccessfully() {

        RegisterRequest request = createRequest();

        when(userRepository.existsByEmail(request.email())).thenReturn(false);
        when(userRepository.existsByUsername(request.username())).thenReturn(false);
        when(passwordEncoder.encode(request.password())).thenReturn("encodedPassword");

        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(1L);
            user.setCreatedAt(LocalDateTime.now());
            user.setUpdatedAt(LocalDateTime.now());
            return user;
        });

        RegisterResponse response = userService.registerUser(request);

        org.junit.jupiter.api.Assertions.assertEquals(1L, response.id());
        org.junit.jupiter.api.Assertions.assertEquals(request.firstName(), response.firstName());
        org.junit.jupiter.api.Assertions.assertEquals(request.lastName(), response.lastName());
        org.junit.jupiter.api.Assertions.assertEquals(request.email(), response.email());
        org.junit.jupiter.api.Assertions.assertEquals(request.username(), response.username());
        org.junit.jupiter.api.Assertions.assertEquals(
                "User registered successfully",
                response.message()
        );

        verify(userRepository).save(any(User.class));
        verify(passwordEncoder).encode(request.password());
    }

    @Test
    void shouldThrowExceptionWhenEmailAlreadyExists() {

        RegisterRequest request = createRequest();

        when(userRepository.existsByEmail(request.email())).thenReturn(true);

        assertThrows(
                ConflictException.class,
                () -> userService.registerUser(request)
        );

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void shouldThrowExceptionWhenUsernameAlreadyExists() {

        RegisterRequest request = createRequest();

        when(userRepository.existsByEmail(request.email())).thenReturn(false);
        when(userRepository.existsByUsername(request.username())).thenReturn(true);

        assertThrows(
                ConflictException.class,
                () -> userService.registerUser(request)
        );

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void shouldEncodePasswordBeforeSavingUser() {

        RegisterRequest request = createRequest();

        when(userRepository.existsByEmail(request.email())).thenReturn(false);
        when(userRepository.existsByUsername(request.username())).thenReturn(false);
        when(passwordEncoder.encode(request.password())).thenReturn("encodedPassword");

        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(1L);
            user.setCreatedAt(LocalDateTime.now());
            return user;
        });

        userService.registerUser(request);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);

        verify(userRepository).save(userCaptor.capture());

        User savedUser = userCaptor.getValue();

        org.junit.jupiter.api.Assertions.assertEquals(
                "encodedPassword",
                savedUser.getPasswordHash()
        );

        org.junit.jupiter.api.Assertions.assertEquals(
                request.email(),
                savedUser.getEmail()
        );

        verify(passwordEncoder).encode(request.password());
    }
}
