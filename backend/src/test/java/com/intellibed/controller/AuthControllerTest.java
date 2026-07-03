package com.intellibed.controller;

import com.intellibed.dto.AuthResponse;
import com.intellibed.dto.LoginRequest;
import com.intellibed.service.AuthService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import com.intellibed.security.JwtAuthenticationFilter;
import com.intellibed.security.JwtTokenProvider;
import com.intellibed.security.CustomUserDetailsService;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = AuthController.class, excludeFilters = @ComponentScan.Filter(
        type = FilterType.ASSIGNABLE_TYPE, classes = JwtAuthenticationFilter.class))
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AuthService authService;

    @MockBean
    private JwtTokenProvider jwtTokenProvider;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    void loginReturnsToken() throws Exception {
        when(authService.login(any())).thenReturn(AuthResponse.builder()
                .token("test-token").tokenType("Bearer").expiresIn(3600000).username("admin").build());

        LoginRequest request = LoginRequest.builder().username("admin").password("admin123").build();

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .with(csrf()))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "admin")
    void profileRequiresAuth() throws Exception {
        when(authService.getProfile("admin")).thenReturn(
                com.intellibed.dto.UserProfileDto.builder().username("admin").build());

        mockMvc.perform(get("/auth/profile"))
                .andExpect(status().isOk());
    }
}
