
package com.minicart.auth.service.impl;

import static org.assertj.core.api.Assertions.registerCustomDateFormat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;

import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.minicart.auth.dto.request.LoginRequest;
import com.minicart.auth.dto.request.RegisterRequest;
import com.minicart.auth.dto.response.LoginResponse;
import com.minicart.auth.dto.response.RegisterResponse;
import com.minicart.auth.entity.User;
import com.minicart.auth.entity.UserRole;
import com.minicart.auth.exception.ConflictException;
import com.minicart.auth.exception.UnauthorizedException;
import com.minicart.auth.repository.UserRepository;
import com.minicart.auth.service.JwtService;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

	@Mock
	private UserRepository userRepository;

	@Mock
	private PasswordEncoder passwordEncoder;

	@Mock
	private JwtService jwtService;

	@InjectMocks
	private UserServiceImpl userService;

	private RegisterRequest createRequest() {
		return new RegisterRequest("Jayanth", "Sai", "jayanth@example.com", "jayanth123", "Password@123");
	}

	private User createUser() {
		User user = new User();
		user.setId(1L);
		user.setFirstName("Jayanth");
		user.setLastName("Sai");
		user.setEmail("jayanth@example.com");
		user.setUsername("jayanth123");
		user.setPasswordHash("encodedPassword");
		return user;
	}

	// Registration tests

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

		assertEquals(1L, response.id());
		assertEquals(request.firstName(), response.firstName());
		assertEquals(request.lastName(), response.lastName());
		assertEquals(request.email(), response.email());
		assertEquals(request.username(), response.username());
		assertEquals("User registered successfully", response.message());

		verify(userRepository).save(any(User.class));
		verify(passwordEncoder).encode(request.password());
	}

	@Test
	void shouldThrowExceptionWhenEmailAlreadyExists() {

		RegisterRequest request = createRequest();

		when(userRepository.existsByEmail(request.email())).thenReturn(true);

		assertThrows(ConflictException.class, () -> userService.registerUser(request));

		verify(userRepository, never()).save(any(User.class));
	}

	@Test
	void shouldThrowExceptionWhenUsernameAlreadyExists() {

		RegisterRequest request = createRequest();

		when(userRepository.existsByEmail(request.email())).thenReturn(false);
		when(userRepository.existsByUsername(request.username())).thenReturn(true);

		assertThrows(ConflictException.class, () -> userService.registerUser(request));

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

		assertEquals("encodedPassword", savedUser.getPasswordHash());
		assertEquals(request.email(), savedUser.getEmail());

		verify(passwordEncoder).encode(request.password());
	}

	// Login tests

	@Test
	void shouldLoginUserSuccessfullyWithEmail() {

		LoginRequest request = new LoginRequest("jayanth@example.com", "Password@123");

		User user = createUser();

		when(userRepository.findByEmail(request.emailOrUsername())).thenReturn(Optional.of(user));

		when(passwordEncoder.matches(request.password(), user.getPasswordHash())).thenReturn(true);

		when(jwtService.generateToken(user)).thenReturn("mock-jwt-token");

		LoginResponse response = userService.loginUser(request);

		assertEquals("mock-jwt-token", response.accessToken());
		assertEquals("Bearer", response.tokenType());
		assertEquals(86400000L, response.expiresIn());
		assertEquals("Login successful", response.message());

		verify(jwtService).generateToken(user);
	}

	@Test
	void shouldLoginUserSuccessfullyWithUsername() {

		LoginRequest request = new LoginRequest("jayanth123", "Password@123");

		User user = createUser();

		when(userRepository.findByEmail(request.emailOrUsername())).thenReturn(Optional.empty());

		when(userRepository.findByUsername(request.emailOrUsername())).thenReturn(Optional.of(user));

		when(passwordEncoder.matches(request.password(), user.getPasswordHash())).thenReturn(true);

		when(jwtService.generateToken(user)).thenReturn("mock-jwt-token");

		LoginResponse response = userService.loginUser(request);

		assertEquals("mock-jwt-token", response.accessToken());
		assertEquals("Bearer", response.tokenType());
		assertEquals("Login successful", response.message());

		verify(userRepository).findByUsername(request.emailOrUsername());
		verify(jwtService).generateToken(user);
	}

	@Test
	void shouldThrowExceptionWhenUserDoesNotExist() {

		LoginRequest request = new LoginRequest("unknown@example.com", "Password@123");

		when(userRepository.findByEmail(request.emailOrUsername())).thenReturn(Optional.empty());

		when(userRepository.findByUsername(request.emailOrUsername())).thenReturn(Optional.empty());

		assertThrows(UnauthorizedException.class, () -> userService.loginUser(request));

		verify(passwordEncoder, never()).matches(any(), any());
		verify(jwtService, never()).generateToken(any());
	}

	@Test
	void shouldThrowExceptionWhenPasswordIsIncorrect() {

		LoginRequest request = new LoginRequest("jayanth@example.com", "WrongPassword");

		User user = createUser();

		when(userRepository.findByEmail(request.emailOrUsername())).thenReturn(Optional.of(user));

		when(passwordEncoder.matches(request.password(), user.getPasswordHash())).thenReturn(false);

		assertThrows(UnauthorizedException.class, () -> userService.loginUser(request));

		verify(jwtService, never()).generateToken(any());
	}

	@Test
	void shouldAssignDefaultUserRoleDuringRegistration() {

		RegisterRequest request = createRequest();

		when(userRepository.existsByEmail(request.email())).thenReturn(false);
		when(userRepository.existsByUsername(request.username())).thenReturn(false);
		when(passwordEncoder.encode(request.password())).thenReturn("encodedPassword");

		when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
			User user = invocation.getArgument(0);
			user.setId(1L);
			return user;
		});

		userService.registerUser(request);

		ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);

		verify(userRepository).save(userCaptor.capture());

		assertEquals(UserRole.USER, userCaptor.getValue().getRole());
	}

	@Test
	void shouldReturnCorrectMessgeWhenEmailAlreadtExists() {

		RegisterRequest request = createRequest();

		when(userRepository.existsByEmail(request.email())).thenReturn(true);

		ConflictException exception = assertThrows(ConflictException.class, () -> userService.registerUser(request));
		assertEquals("Email is already registered", exception.getMessage());
		verify(userRepository, never()).save(any(User.class));
	}

	@Test
	void shouldReturnCorrectMessageWhenUsernameAlreadyExists() {

		RegisterRequest request = createRequest();

		when(userRepository.existsByEmail(request.email())).thenReturn(false);
		when(userRepository.existsByUsername(request.username())).thenReturn(true);

		ConflictException exception = assertThrows(ConflictException.class, () -> userService.registerUser(request));
		assertEquals("Username is already taken", exception.getMessage());
		verify(userRepository, never()).save(any(User.class));
	}
}
