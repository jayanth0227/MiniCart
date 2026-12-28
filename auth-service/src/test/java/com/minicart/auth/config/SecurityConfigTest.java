
package com.minicart.auth.config;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.DefaultSecurityFilterChain;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfigurationSource;

class SecurityConfigTest {

	@Test
	void shouldCreateSecurityFilterChain() throws Exception {

		JwtAuthenticationFilter jwtFilter = mock(JwtAuthenticationFilter.class);

		SecurityConfig securityConfig = new SecurityConfig(jwtFilter);

		CorsConfigurationSource corsConfigurationSource = mock(CorsConfigurationSource.class);

		HttpSecurity http = mock(HttpSecurity.class, RETURNS_DEEP_STUBS);

		when(http.csrf(any())).thenReturn(http);
		when(http.sessionManagement(any())).thenReturn(http);
		when(http.authorizeHttpRequests(any())).thenReturn(http);
		when(http.exceptionHandling(any())).thenReturn(http);
		when(http.addFilterBefore(any(), any())).thenReturn(http);
		when(http.build()).thenReturn(mock(DefaultSecurityFilterChain.class));
		when(http.cors(any())).thenReturn(http);

		SecurityFilterChain filterChain = securityConfig.securityFilterChain(http, corsConfigurationSource);

		assertNotNull(filterChain);

		verify(http).build();
	}
}
