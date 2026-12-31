package com.minicart.auth.config;

import static org.mockito.Mockito.mock;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.webAppContextSetup;

import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.core.env.MapPropertySource;
import org.springframework.mock.web.MockServletContext;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.support.AnnotationConfigWebApplicationContext;

import com.minicart.auth.service.JwtService;

class SecurityAuthorizationIntegrationTest {

    private AnnotationConfigWebApplicationContext context;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {

        context = new AnnotationConfigWebApplicationContext();
        context.setServletContext(new MockServletContext());

        context.getEnvironment().getPropertySources().addFirst(
                new MapPropertySource("testProperties", Map.of(
                        "cors.allowed-origins", "http://localhost:3000",
                        "cors.allowed-methods", "GET,POST,PUT,DELETE,OPTIONS",
                        "cors.allowed-headers", "*"
                ))
        );

        context.register(TestConfig.class);
        context.refresh();

        mockMvc = webAppContextSetup(context)
                .apply(springSecurity())
                .build();
    }

    @AfterEach
    void tearDown() {
        if (context != null) {
            context.close();
        }
    }

    @Test
    void shouldAllowAdminAccess() throws Exception {

        mockMvc.perform(get("/api/v1/test/admin")
                .with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk());
    }

    @Test
    void shouldReturnForbiddenForUserWithoutAdminRole() throws Exception {

        mockMvc.perform(get("/api/v1/test/admin")
                .with(user("testuser").roles("USER")))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldReturnUnauthorizedForUnauthenticatedUser() throws Exception {

        mockMvc.perform(get("/api/v1/test/admin"))
                .andExpect(status().isUnauthorized());
    }

    @Configuration
    @Import(SecurityConfig.class)
    static class TestConfig {

        @Bean
        JwtService jwtService() {
            return mock(JwtService.class);
        }

        @Bean
        UserDetailsService userDetailsService() {
            return mock(UserDetailsService.class);
        }

        @Bean
        JwtAuthenticationFilter jwtAuthenticationFilter(
                JwtService jwtService,
                UserDetailsService userDetailsService) {

            return new JwtAuthenticationFilter(jwtService, userDetailsService);
        }

        @Bean
        TestAdminController testAdminController() {
            return new TestAdminController();
        }
    }

    @RestController
    static class TestAdminController {

        @GetMapping("/api/v1/test/admin")
        @org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMIN')")
        public String adminOnly() {
            return "Admin Access Granted";
        }
    }
}
