package com.archivalia.auth.service;

import com.archivalia.auth.dto.*;
import com.archivalia.auth.entity.OtpVerification;
import com.archivalia.auth.entity.Role;
import com.archivalia.auth.entity.Status;
import com.archivalia.auth.entity.User;
import com.archivalia.auth.repository.OtpVerificationRepository;
import com.archivalia.auth.repository.UserRepository;
import com.archivalia.auth.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AuthService {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final UserRepository userRepository;
    private final OtpVerificationRepository otpVerificationRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final EmailService emailService;

    public AuthService(UserRepository userRepository,
                       OtpVerificationRepository otpVerificationRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService,
                       EmailService emailService) {
        this.userRepository = userRepository;
        this.otpVerificationRepository = otpVerificationRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.emailService = emailService;
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmailIgnoreCase(request.getEmail().trim())
                .orElseThrow(() -> new RuntimeException("Email or password is incorrect."));

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new RuntimeException("Email or password is incorrect.");
        }

        if (user.getStatus() != Status.ACTIVE) {
            throw new RuntimeException("Account is inactive. Contact the library administrator.");
        }

        String token = jwtService.generateToken(user);
        AuthResponse.UserSession session = new AuthResponse.UserSession(
                user.getUserId(),
                user.getName(),
                user.getEmail(),
                user.getRole().name(),
                user.getPhone()
        );

        return new AuthResponse(token, session);
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = request.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new RuntimeException("An account with that email already exists.");
        }

        long count = userRepository.count();
        String generatedUserId = "USR-" + (100 + count + 1);

        User user = new User(
                generatedUserId,
                request.getName().trim(),
                email,
                passwordEncoder.encode(request.getPassword()),
                request.getPhone() != null ? request.getPhone().trim() : "9876543210",
                Role.USER,
                Status.ACTIVE
        );

        User saved = userRepository.save(user);
        String token = jwtService.generateToken(saved);
        AuthResponse.UserSession session = new AuthResponse.UserSession(
                saved.getUserId(),
                saved.getName(),
                saved.getEmail(),
                saved.getRole().name(),
                saved.getPhone()
        );

        return new AuthResponse(token, session);
    }

    @Transactional
    public OtpResponse sendRegistrationOtp(SendOtpRequest request) {
        String email = request.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new RuntimeException("An account with that email already exists. Please sign in.");
        }

        String otp = generateNumericOtp();
        LocalDateTime expiresAt = LocalDateTime.now().plusMinutes(5);

        OtpVerification verification = otpVerificationRepository
                .findTopByEmailIgnoreCaseOrderByCreatedAtDesc(email)
                .orElse(new OtpVerification());

        verification.setEmail(email);
        verification.setOtpCode(otp);
        verification.setName(request.getName().trim());
        verification.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        verification.setPhone(request.getPhone() != null && !request.getPhone().trim().isEmpty()
                ? request.getPhone().trim() : "9876543210");
        verification.setExpiresAt(expiresAt);
        verification.setAttemptCount(0);
        verification.setVerified(false);
        verification.setCreatedAt(LocalDateTime.now());

        otpVerificationRepository.save(verification);

        boolean sent = emailService.sendOtpEmail(email, request.getName(), otp);
        String msg = sent
                ? "A 6-digit verification code has been dispatched to " + email
                : "Verification code generated for " + email;

        // In live mode (sent=true), user checks their inbox. In demo mode (sent=false), provide debug hint.
        String debugCode = sent ? null : otp;
        return new OtpResponse(true, msg, email, 300, debugCode);
    }

    @Transactional
    public AuthResponse verifyRegistrationOtp(VerifyOtpRequest request) {
        String email = request.getEmail().trim().toLowerCase();
        String submittedOtp = request.getOtp().trim();

        OtpVerification verification = otpVerificationRepository
                .findTopByEmailIgnoreCaseOrderByCreatedAtDesc(email)
                .orElseThrow(() -> new RuntimeException("No pending verification found for " + email + ". Please register again."));

        if (verification.isVerified()) {
            throw new RuntimeException("This email has already been verified. Please sign in.");
        }

        if (verification.isExpired()) {
            throw new RuntimeException("Verification code has expired. Please request a new code.");
        }

        if (verification.getAttemptCount() >= 5) {
            throw new RuntimeException("Too many invalid attempts. For your security, please request a new verification code.");
        }

        if (!verification.getOtpCode().equals(submittedOtp)) {
            verification.setAttemptCount(verification.getAttemptCount() + 1);
            otpVerificationRepository.save(verification);
            int remaining = 5 - verification.getAttemptCount();
            throw new RuntimeException("Invalid verification code. " + (remaining > 0 ? remaining + " attempt(s) remaining." : "Please request a new code."));
        }

        verification.setVerified(true);
        otpVerificationRepository.save(verification);

        // Check if user already exists or create new user
        User user;
        if (userRepository.existsByEmailIgnoreCase(email)) {
            user = userRepository.findByEmailIgnoreCase(email).get();
            user.setStatus(Status.ACTIVE);
            user = userRepository.save(user);
        } else {
            long count = userRepository.count();
            String generatedUserId = "USR-" + (100 + count + 1);
            user = new User(
                    generatedUserId,
                    verification.getName() != null ? verification.getName() : "Learner",
                    email,
                    verification.getPasswordHash() != null ? verification.getPasswordHash() : passwordEncoder.encode("user123"),
                    verification.getPhone() != null ? verification.getPhone() : "9876543210",
                    Role.USER,
                    Status.ACTIVE
            );
            user = userRepository.save(user);
        }

        String token = jwtService.generateToken(user);
        AuthResponse.UserSession session = new AuthResponse.UserSession(
                user.getUserId(),
                user.getName(),
                user.getEmail(),
                user.getRole().name(),
                user.getPhone()
        );

        return new AuthResponse(token, session);
    }

    @Transactional
    public OtpResponse resendOtp(ResendOtpRequest request) {
        String email = request.getEmail().trim().toLowerCase();
        OtpVerification verification = otpVerificationRepository
                .findTopByEmailIgnoreCaseOrderByCreatedAtDesc(email)
                .orElseThrow(() -> new RuntimeException("No active registration found for " + email + ". Please register again."));

        if (verification.isVerified()) {
            throw new RuntimeException("This email has already been verified. Please sign in.");
        }

        String newOtp = generateNumericOtp();
        verification.setOtpCode(newOtp);
        verification.setExpiresAt(LocalDateTime.now().plusMinutes(5));
        verification.setAttemptCount(0);
        verification.setCreatedAt(LocalDateTime.now());
        otpVerificationRepository.save(verification);

        boolean sent = emailService.sendOtpEmail(email, verification.getName(), newOtp);
        String msg = sent
                ? "A fresh 6-digit verification code has been sent to " + email
                : "A fresh verification code has been generated for " + email;

        String debugCode = sent ? null : newOtp;
        return new OtpResponse(true, msg, email, 300, debugCode);
    }

    @Transactional(readOnly = true)
    public UserProfileDto getCurrentUser(String email) {
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return toDto(user);
    }

    @Transactional
    public UserProfileDto updateProfile(String currentEmail, UpdateProfileRequest request) {
        User user = userRepository.findByEmailIgnoreCase(currentEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setName(request.getName().trim());
        user.setEmail(request.getEmail().trim().toLowerCase());
        if (request.getPhone() != null) {
            user.setPhone(request.getPhone().trim());
        }

        User updated = userRepository.save(user);
        return toDto(updated);
    }

    @Transactional(readOnly = true)
    public List<UserProfileDto> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    private UserProfileDto toDto(User user) {
        return new UserProfileDto(
                user.getUserId(),
                user.getName(),
                user.getEmail(),
                user.getPhone(),
                user.getRole().name(),
                user.getStatus().name()
        );
    }

    private String generateNumericOtp() {
        int code = 100000 + SECURE_RANDOM.nextInt(900000);
        return String.valueOf(code);
    }
}
