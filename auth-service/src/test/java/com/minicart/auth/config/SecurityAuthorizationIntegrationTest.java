package com.minicart.auth.config;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityAuthorizationIntegrationTest {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void shouldReturnForbiddenForUserWithoutAdminRole() throws Exception {

		mockMvc.perform(get("/api/v1/test/admin").with(user("testuser")
				.authorities(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_USER"))))
				.andExpect(status().isForbidden());
	}

	@TestConfiguration
	static class TestControllerConfiguration {

		@Bean
		TestAdminController testAdminController() {
			return new TestAdminController();
		}
	}

	@RestController
	static class TestAdminController {

		@GetMapping("/api/v1/test/admin")
		public String adminOnly() {
			return "Admin Access Granted";
		}
	}
}