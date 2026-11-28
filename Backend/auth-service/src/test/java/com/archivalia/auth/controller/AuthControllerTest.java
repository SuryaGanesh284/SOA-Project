package com.archivalia.auth.controller;

import com.archivalia.auth.dto.*;
import com.archivalia.auth.exception.GlobalExceptionHandler;
import com.archivalia.auth.service.AuthService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    private MockMvc mockMvc;

    @Mock
    private AuthService authService;

    @InjectMocks
    private AuthController authController;

    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(authController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
        objectMapper = new ObjectMapper();
    }

    @Test
    @DisplayName("POST /api/v1/auth/login should return 200 OK and JWT payload")
    void testLogin_ReturnsOk() throws Exception {
        LoginRequest request = new LoginRequest("user@archivalia.test", "user123");
        AuthResponse.UserSession session = new AuthResponse.UserSession("USR-101", "Ben Bradle", "user@archivalia.test", "USER", "9876543210");
        AuthResponse response = new AuthResponse("jwt.mock.token", session);

        when(authService.login(any(LoginRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("jwt.mock.token"))
                .andExpect(jsonPath("$.session.userId").value("USR-101"))
                .andExpect(jsonPath("$.session.email").value("user@archivalia.test"));
    }

    @Test
    @DisplayName("POST /api/v1/auth/login should return 400 Bad Request on invalid credentials")
    void testLogin_InvalidCredentials_ReturnsBadRequest() throws Exception {
        LoginRequest request = new LoginRequest("user@archivalia.test", "badpassword");

        when(authService.login(any(LoginRequest.class))).thenThrow(new IllegalArgumentException("Email or password is incorrect."));

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Email or password is incorrect."));
    }

    @Test
    @DisplayName("POST /api/v1/auth/login should return 400 Bad Request with validation errors on blank email")
    void testLogin_ValidationFailure_ReturnsValidationErrors() throws Exception {
        LoginRequest invalidRequest = new LoginRequest("", "secret123");

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.validationErrors.email").exists());
    }

    @Test
    @DisplayName("POST /api/v1/auth/register should return 200 OK and new user session")
    void testRegister_ReturnsOk() throws Exception {
        RegisterRequest request = new RegisterRequest("Alice Scholar", "alice@archivalia.test", "secret123", "9876543210");
        AuthResponse.UserSession session = new AuthResponse.UserSession("USR-102", "Alice Scholar", "alice@archivalia.test", "USER", "9876543210");
        AuthResponse response = new AuthResponse("jwt.new.token", session);

        when(authService.register(any(RegisterRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("jwt.new.token"))
                .andExpect(jsonPath("$.session.name").value("Alice Scholar"));
    }

    @Test
    @DisplayName("POST /api/v1/auth/send-otp should return 200 OK with OtpResponse")
    void testSendOtp_ReturnsOk() throws Exception {
        SendOtpRequest request = new SendOtpRequest("Ravi Varma", "ravi@archivalia.test", "pass123", "9876543210");
        OtpResponse response = new OtpResponse(true, "OTP dispatched", "ravi@archivalia.test", 300, "123456");

        when(authService.sendRegistrationOtp(any(SendOtpRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/auth/send-otp")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.email").value("ravi@archivalia.test"))
                .andExpect(jsonPath("$.debugOtp").value("123456"));
    }

    @Test
    @DisplayName("POST /api/v1/auth/verify-otp should return 200 OK with AuthResponse on valid code")
    void testVerifyOtp_ReturnsOk() throws Exception {
        VerifyOtpRequest request = new VerifyOtpRequest("ravi@archivalia.test", "123456");
        AuthResponse.UserSession session = new AuthResponse.UserSession("USR-105", "Ravi Varma", "ravi@archivalia.test", "USER", "9876543210");
        AuthResponse response = new AuthResponse("jwt.verified.token", session);

        when(authService.verifyRegistrationOtp(any(VerifyOtpRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/auth/verify-otp")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("jwt.verified.token"))
                .andExpect(jsonPath("$.session.email").value("ravi@archivalia.test"));
    }
}
