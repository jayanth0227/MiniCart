
package com.minicart.auth.controller;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.minicart.auth.repository.UserRepository;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@TestPropertySource(properties = { "spring.datasource.url=jdbc:h2:mem:authintegrationdb",
		"spring.datasource.driver-class-name=org.h2.Driver", "spring.datasource.username=sa",
		"spring.datasource.password=", "spring.jpa.hibernate.ddl-auto=create-drop",
		"app.jwt.secret=VGhpc0lzQVRlc3RTZWNyZXRLZXlGb3JNaW5pQ2FydDEyMzQ1Njc4OTA=" })
class AuthApiIntegrationTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	private final String email = "integration@example.com";
	private final String username = "integrationuser";
	private final String password = "Password@123";

	private String registerRequest(String firstName, String lastName, String email, String username, String password) {

		return """
				{
				    "firstName": "%s",
				    "lastName": "%s",
				    "email": "%s",
				    "username": "%s",
				    "password": "%s"
				}
				""".formatted(firstName, lastName, email, username, password);
	}

	private String loginRequest(String emailOrUsername, String password) {

		return """
				{
				    "emailOrUsername": "%s",
				    "password": "%s"
				}
				""".formatted(emailOrUsername, password);
	}

	private void registerValidUser() throws Exception {

		mockMvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON)
				.content(registerRequest("Test", "User", email, username, password))).andExpect(status().isCreated());
	}

	@Test
	void registerUser_shouldReturn201AndSaveUser() throws Exception {

		mockMvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON)
				.content(registerRequest("Test", "User", email, username, password))).andExpect(status().isCreated())
				.andExpect(jsonPath("$.message").value("User registered successfully"));

		var savedUser = userRepository.findByEmail(email).orElseThrow();

		assertTrue(passwordEncoder.matches(password, savedUser.getPasswordHash()));

		assertTrue(savedUser.getRole().name().equals("USER"));
	}

	@Test
	void registerUser_shouldReturn409ForDuplicateEmail() throws Exception {

		registerValidUser();

		mockMvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON)
				.content(registerRequest("Another", "User", email, "anotheruser", password)))
				.andExpect(status().isConflict());
	}

	@Test
	void registerUser_shouldReturn409ForDuplicateUsername() throws Exception {

		registerValidUser();

		mockMvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON)
				.content(registerRequest("Another", "User", "another@example.com", username, password)))
				.andExpect(status().isConflict());
	}

	@Test
	void registerUser_shouldReturn400ForInvalidRequest() throws Exception {

		String invalidRequest = """
				{
				    "firstName": "",
				    "lastName": "User",
				    "email": "invalid-email",
				    "username": "ab",
				    "password": "123"
				}
				""";

		mockMvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON).content(invalidRequest))
				.andExpect(status().isBadRequest());
	}

	@Test
	void loginUser_shouldReturn200AndJwtToken() throws Exception {

		registerValidUser();

		mockMvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
				.content(loginRequest(email, password))).andExpect(status().isOk())
				.andExpect(jsonPath("$.accessToken").isNotEmpty())
				.andExpect(jsonPath("$.message").value("Login successful"));
	}

	@Test
	void loginUser_shouldAllowUsernameLogin() throws Exception {

		registerValidUser();

		mockMvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
				.content(loginRequest(username, password))).andExpect(status().isOk())
				.andExpect(jsonPath("$.accessToken").isNotEmpty());
	}

	@Test
	void loginUser_shouldReturn401ForWrongPassword() throws Exception {

		registerValidUser();

		mockMvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
				.content(loginRequest(email, "WrongPassword@123"))).andExpect(status().isUnauthorized());
	}

	@Test
	void loginUser_shouldReturn401ForUnknownUser() throws Exception {

		mockMvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
				.content(loginRequest("unknown@example.com", password))).andExpect(status().isUnauthorized());
	}

	@Test
	void loginUser_shouldReturn400ForMissingFields() throws Exception {

		String invalidRequest = """
				{
				    "emailOrUsername": "",
				    "password": ""
				}
				""";

		mockMvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON).content(invalidRequest))
				.andExpect(status().isBadRequest());
	}
}
