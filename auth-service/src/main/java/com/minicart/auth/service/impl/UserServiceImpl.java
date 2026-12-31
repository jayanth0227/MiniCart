package com.minicart.auth.service.impl;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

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
import com.minicart.auth.service.UserService;

@Service
public class UserServiceImpl implements UserService {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final JwtService jwtService;

	public UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
		this.jwtService = jwtService;
	}

	@Override
	public RegisterResponse registerUser(RegisterRequest request) {

		if (userRepository.existsByEmail(request.email())) {
			throw new ConflictException("Email is already registered");
		}

		if (userRepository.existsByUsername(request.username())) {
			throw new ConflictException("Username is already taken");
		}

		User user = new User();

		user.setFirstName(request.firstName());
		user.setLastName(request.lastName());
		user.setEmail(request.email());
		user.setUsername(request.username());

		// Store the encoded password, never the plain-text password.
		user.setPasswordHash(passwordEncoder.encode(request.password()));
		user.setRole(UserRole.USER);

		User savedUser = userRepository.save(user);

		return new RegisterResponse(savedUser.getId(), savedUser.getFirstName(), savedUser.getLastName(),
				savedUser.getEmail(), savedUser.getUsername(), "User registered successfully",
				savedUser.getCreatedAt());
	}

	@Override
	public LoginResponse loginUser(LoginRequest request) {

		User user = userRepository.findByEmail(request.emailOrUsername())
				.or(() -> userRepository.findByUsername(request.emailOrUsername()))
				.orElseThrow(() -> new UnauthorizedException("Invalid email/username or password"));

		if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {

			throw new UnauthorizedException("Invalid email/username or password");
		}

		String token = jwtService.generateToken(user);

		return new LoginResponse(token, "Bearer", 86400000L, "Login successful");
	}
}
