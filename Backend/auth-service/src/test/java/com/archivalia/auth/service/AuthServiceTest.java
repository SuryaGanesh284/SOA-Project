package com.archivalia.auth.service;

import com.archivalia.auth.dto.*;
import com.archivalia.auth.entity.OtpVerification;
import com.archivalia.auth.entity.Role;
import com.archivalia.auth.entity.Status;
import com.archivalia.auth.entity.User;
import com.archivalia.auth.repository.OtpVerificationRepository;
import com.archivalia.auth.repository.UserRepository;
import com.archivalia.auth.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private OtpVerificationRepository otpVerificationRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @Mock
    private EmailService emailService;

    @InjectMocks
    private AuthService authService;

    private User sampleUser;

    @BeforeEach
    void setUp() {
        sampleUser = new User(
                "USR-101",
                "Ben Bradle",
                "user@archivalia.test",
                "encoded_password_hash",
                "9876543210",
                Role.USER,
                Status.ACTIVE
        );
    }

    @Test
    @DisplayName("Should successfully authenticate user with valid credentials")
    void testLogin_Success() {
        LoginRequest request = new LoginRequest("user@archivalia.test", "user123");

        when(userRepository.findByEmailIgnoreCase("user@archivalia.test")).thenReturn(Optional.of(sampleUser));
        when(passwordEncoder.matches("user123", "encoded_password_hash")).thenReturn(true);
        when(jwtService.generateToken(sampleUser)).thenReturn("mock.jwt.token");

        AuthResponse response = authService.login(request);

        assertThat(response).isNotNull();
        assertThat(response.getToken()).isEqualTo("mock.jwt.token");
        assertThat(response.getSession().getUserId()).isEqualTo("USR-101");
        assertThat(response.getSession().getName()).isEqualTo("Ben Bradle");
        assertThat(response.getSession().getRole()).isEqualTo("USER");
    }

    @Test
    @DisplayName("Should throw exception when user email is not found")
    void testLogin_EmailNotFound_ThrowsException() {
        LoginRequest request = new LoginRequest("unknown@archivalia.test", "pass123");

        when(userRepository.findByEmailIgnoreCase("unknown@archivalia.test")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Email or password is incorrect.");
    }

    @Test
    @DisplayName("Should throw exception when password does not match")
    void testLogin_PasswordMismatch_ThrowsException() {
        LoginRequest request = new LoginRequest("user@archivalia.test", "wrongpassword");

        when(userRepository.findByEmailIgnoreCase("user@archivalia.test")).thenReturn(Optional.of(sampleUser));
        when(passwordEncoder.matches("wrongpassword", "encoded_password_hash")).thenReturn(false);

        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Email or password is incorrect.");
    }

    @Test
    @DisplayName("Should successfully register a new user")
    void testRegister_Success() {
        RegisterRequest request = new RegisterRequest("New Scholar", "new@archivalia.test", "secret123", "9876543299");

        when(userRepository.existsByEmailIgnoreCase("new@archivalia.test")).thenReturn(false);
        when(userRepository.count()).thenReturn(10L);
        when(passwordEncoder.encode("secret123")).thenReturn("hashed_secret");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(jwtService.generateToken(any(User.class))).thenReturn("new.user.jwt.token");

        AuthResponse response = authService.register(request);

        assertThat(response).isNotNull();
        assertThat(response.getToken()).isEqualTo("new.user.jwt.token");
        assertThat(response.getSession().getUserId()).isEqualTo("USR-111");
        assertThat(response.getSession().getName()).isEqualTo("New Scholar");
        assertThat(response.getSession().getEmail()).isEqualTo("new@archivalia.test");

        verify(userRepository).save(any(User.class));
    }

    @Test
    @DisplayName("Should reject registration if email is already in use")
    void testRegister_DuplicateEmail_ThrowsException() {
        RegisterRequest request = new RegisterRequest("Duplicate User", "user@archivalia.test", "pass123", "9876543210");

        when(userRepository.existsByEmailIgnoreCase("user@archivalia.test")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(request))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("An account with that email already exists.");

        verify(userRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should dispatch OTP when new user initiates registration")
    void testSendRegistrationOtp_Success() {
        SendOtpRequest request = new SendOtpRequest("Ravi Varma", "ravi@archivalia.test", "pass123", "9876543200");

        when(userRepository.existsByEmailIgnoreCase("ravi@archivalia.test")).thenReturn(false);
        when(otpVerificationRepository.findTopByEmailIgnoreCaseOrderByCreatedAtDesc("ravi@archivalia.test"))
                .thenReturn(Optional.empty());
        when(passwordEncoder.encode("pass123")).thenReturn("encoded_pass");
        when(emailService.sendOtpEmail(eq("ravi@archivalia.test"), eq("Ravi Varma"), anyString())).thenReturn(true);

        OtpResponse response = authService.sendRegistrationOtp(request);

        assertThat(response).isNotNull();
        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getEmail()).isEqualTo("ravi@archivalia.test");
        assertThat(response.getDebugOtp()).isNull(); // Real email sent; code is delivered to inbox!

        verify(otpVerificationRepository).save(any(OtpVerification.class));
        verify(emailService).sendOtpEmail(eq("ravi@archivalia.test"), eq("Ravi Varma"), anyString());
    }

    @Test
    @DisplayName("Should successfully verify correct OTP and activate user account")
    void testVerifyRegistrationOtp_Success() {
        OtpVerification verification = new OtpVerification(
                "ravi@archivalia.test",
                "123456",
                "Ravi Varma",
                "hashed_pass",
                "9876543200",
                LocalDateTime.now().plusMinutes(5)
        );

        when(otpVerificationRepository.findTopByEmailIgnoreCaseOrderByCreatedAtDesc("ravi@archivalia.test"))
                .thenReturn(Optional.of(verification));
        when(userRepository.existsByEmailIgnoreCase("ravi@archivalia.test")).thenReturn(false);
        when(userRepository.count()).thenReturn(10L);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(jwtService.generateToken(any(User.class))).thenReturn("verified.jwt.token");

        VerifyOtpRequest request = new VerifyOtpRequest("ravi@archivalia.test", "123456");
        AuthResponse response = authService.verifyRegistrationOtp(request);

        assertThat(response).isNotNull();
        assertThat(response.getToken()).isEqualTo("verified.jwt.token");
        assertThat(response.getSession().getEmail()).isEqualTo("ravi@archivalia.test");
        assertThat(response.getSession().getName()).isEqualTo("Ravi Varma");
        assertThat(verification.isVerified()).isTrue();

        verify(otpVerificationRepository).save(verification);
        verify(userRepository).save(any(User.class));
    }

    @Test
    @DisplayName("Should reject invalid OTP and increment attempt count")
    void testVerifyRegistrationOtp_WrongCode_ThrowsException() {
        OtpVerification verification = new OtpVerification(
                "ravi@archivalia.test",
                "123456",
                "Ravi Varma",
                "hashed_pass",
                "9876543200",
                LocalDateTime.now().plusMinutes(5)
        );

        when(otpVerificationRepository.findTopByEmailIgnoreCaseOrderByCreatedAtDesc("ravi@archivalia.test"))
                .thenReturn(Optional.of(verification));

        VerifyOtpRequest request = new VerifyOtpRequest("ravi@archivalia.test", "999999");

        assertThatThrownBy(() -> authService.verifyRegistrationOtp(request))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Invalid verification code");

        assertThat(verification.getAttemptCount()).isEqualTo(1);
        verify(otpVerificationRepository).save(verification);
    }

    @Test
    @DisplayName("Should retrieve all users as DTOs")
    void testGetAllUsers() {
        when(userRepository.findAll()).thenReturn(List.of(sampleUser));

        List<UserProfileDto> users = authService.getAllUsers();

        assertThat(users).hasSize(1);
        assertThat(users.get(0).getEmail()).isEqualTo("user@archivalia.test");
        assertThat(users.get(0).getUserId()).isEqualTo("USR-101");
    }
}
