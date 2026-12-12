package app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import app.config.JwtUtil;
import app.dao.AdminDao;
import app.entity.Auth;
import app.repository.AuthRepository;
import app.service.EmailService;
import app.service.OtpService;
import app.service.impl.AuthServiceimpl;

@ExtendWith(MockitoExtension.class)
class AuthServiceRegistrationTests {

    private static final String EMAIL = "pending@example.com";

    @Mock
    private AuthRepository authRepository;

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private EmailService emailService;

    @Mock
    private AdminDao adminDao;

    @Mock
    private OtpService otpService;

    @InjectMocks
    private AuthServiceimpl authService;

    @Test
    void registrationResendsOtpForAnUnverifiedAccountWithSameRole() {
        Auth pendingUser = existingUser("USER", false);
        when(authRepository.getByEmail(EMAIL)).thenReturn(pendingUser);
        when(authRepository.updatePendingRegistrationOtp(eq(EMAIL), any()))
                .thenReturn(1);

        String result = authService.register(registrationRequest("user"));

        assertEquals(
                "Registration successful. A new verification OTP was sent to your email.",
                result
        );
        ArgumentCaptor<String> otpCaptor = ArgumentCaptor.forClass(String.class);
        verify(authRepository).updatePendingRegistrationOtp(
                eq(EMAIL),
                otpCaptor.capture()
        );
        assertTrue(otpCaptor.getValue().matches("\\d{6}"));
        assertNotEquals(pendingUser.getOtp(), otpCaptor.getValue());
        verify(emailService).sendOtp(EMAIL, otpCaptor.getValue());
        verify(authRepository, never()).register(any(Auth.class));
    }

    @Test
    void registrationStillRejectsVerifiedAccounts() {
        when(authRepository.getByEmail(EMAIL)).thenReturn(existingUser("USER", true));

        assertEquals(
                "Email already registered",
                authService.register(registrationRequest("user"))
        );
        verify(authRepository, never())
                .updatePendingRegistrationOtp(eq(EMAIL), any());
        verify(emailService, never()).sendOtp(any(), any());
    }

    @Test
    void registrationDoesNotReusePendingAccountForDifferentRole() {
        when(authRepository.getByEmail(EMAIL)).thenReturn(existingUser("VENDOR", false));

        assertEquals(
                "Email already registered",
                authService.register(registrationRequest("user"))
        );
        verify(authRepository, never())
                .updatePendingRegistrationOtp(eq(EMAIL), any());
        verify(emailService, never()).sendOtp(any(), any());
    }

    @Test
    void resendRegistrationOtpSendsCodeForPendingAccount() {
        Auth pendingUser = existingUser("USER", false);
        when(authRepository.getByEmail(EMAIL)).thenReturn(pendingUser);
        when(authRepository.updatePendingRegistrationOtp(eq(EMAIL), any()))
                .thenReturn(1);

        String result = authService.resendRegistrationOtp(EMAIL);

        assertEquals("A new verification OTP was sent to your email.", result);
        ArgumentCaptor<String> otpCaptor = ArgumentCaptor.forClass(String.class);
        verify(authRepository).updatePendingRegistrationOtp(
                eq(EMAIL),
                otpCaptor.capture()
        );
        assertNotEquals(pendingUser.getOtp(), otpCaptor.getValue());
        verify(emailService).sendOtp(EMAIL, otpCaptor.getValue());
    }

    @Test
    void resendRegistrationOtpRejectsVerifiedAccount() {
        when(authRepository.getByEmail(EMAIL)).thenReturn(existingUser("USER", true));

        assertEquals(
                "This email is already verified. Please sign in instead.",
                authService.resendRegistrationOtp(EMAIL)
        );
        verify(authRepository, never())
                .updatePendingRegistrationOtp(eq(EMAIL), any());
        verify(emailService, never()).sendOtp(any(), any());
    }

    private static Auth existingUser(String role, boolean emailVerified) {
        Auth user = new Auth();
        user.setEmail(EMAIL);
        user.setRole(role);
        user.setEmailVerified(emailVerified);
        user.setOtp("123456");
        return user;
    }

    private static Auth registrationRequest(String role) {
        Auth request = new Auth();
        request.setEmail(EMAIL);
        request.setRole(role);
        request.setPassword("ValidPass123!");
        return request;
    }
}
