package com.minicart.auth.config;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.io.IOException;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;

import com.minicart.auth.service.JwtService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;

@ExtendWith(MockitoExtension.class)
class JwtAuthenticationFilterTest {

    @Mock
    private JwtService jwtService;

    @Mock
    private UserDetailsService userDetailsService;

    @Mock
    private FilterChain filterChain;

    @InjectMocks
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    private MockHttpServletRequest request;
    private MockHttpServletResponse response;

    @BeforeEach
    void setUp() {
        request = new MockHttpServletRequest();
        response = new MockHttpServletResponse();
    }

    @AfterEach
    void cleanUp() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void shouldContinueWhenAuthorizationHeaderIsMissing()
            throws ServletException, IOException {

        assertDoesNotThrow(() ->
                jwtAuthenticationFilter.doFilter(
                        request, response, filterChain));

        assertNull(SecurityContextHolder.getContext().getAuthentication());

        verify(filterChain).doFilter(request, response);
    }

    @Test
    void shouldContinueWhenBearerTokenIsMissing()
            throws ServletException, IOException {

        request.addHeader("Authorization", "Basic abc123");

        jwtAuthenticationFilter.doFilter(request, response, filterChain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());

        verify(filterChain).doFilter(request, response);
    }

    @Test
    void shouldAuthenticateWhenTokenIsValid()
            throws ServletException, IOException {

        request.addHeader("Authorization", "Bearer valid-token");

        UserDetails userDetails = User.withUsername("jayanth_test")
                .password("password")
                .authorities("ROLE_USER")
                .build();

        when(jwtService.extractUsername("valid-token"))
                .thenReturn("jayanth_test");

        when(userDetailsService.loadUserByUsername("jayanth_test"))
                .thenReturn(userDetails);

        when(jwtService.isTokenValid("valid-token", "jayanth_test"))
                .thenReturn(true);

        jwtAuthenticationFilter.doFilter(request, response, filterChain);

        assertNotNull(SecurityContextHolder.getContext().getAuthentication());
        assertEquals(
                "jayanth_test",
                SecurityContextHolder.getContext()
                        .getAuthentication().getName());

        verify(filterChain).doFilter(request, response);
    }

    @Test
    void shouldClearContextWhenTokenIsInvalid()
            throws ServletException, IOException {

        request.addHeader("Authorization", "Bearer invalid-token");

        when(jwtService.extractUsername("invalid-token"))
                .thenThrow(new IllegalArgumentException("Invalid token"));

        jwtAuthenticationFilter.doFilter(request, response, filterChain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());

        verify(filterChain).doFilter(request, response);
    }

    @Test
    void shouldNotAuthenticateAgainWhenAlreadyAuthenticated()
            throws ServletException, IOException {

        SecurityContextHolder.getContext().setAuthentication(
                new org.springframework.security.authentication
                        .UsernamePasswordAuthenticationToken(
                                "existing-user", null));

        request.addHeader("Authorization", "Bearer valid-token");

        when(jwtService.extractUsername("valid-token"))
                .thenReturn("jayanth_test");

        jwtAuthenticationFilter.doFilter(request, response, filterChain);

        assertEquals(
                "existing-user",
                SecurityContextHolder.getContext()
                        .getAuthentication().getName());

        verifyNoInteractions(userDetailsService);
        verify(filterChain).doFilter(request, response);
    }
}
