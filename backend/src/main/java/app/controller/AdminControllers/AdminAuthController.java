package app.controller.AdminControllers;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;

import app.dto.LoginRequest;
import app.dto.LoginResponse;
import app.dto.OtpVerificationRequest;
import app.dto.OtpVerificationResponse;
import app.dto.ResendOtpRequest;
import app.dto.ResendOtpResponse;
import app.dto.ForgotPasswordRequest;
import app.dto.ForgotPasswordResponse;
import app.dto.ChangePasswordRequest;
import app.dto.ChangePasswordResponse;

import app.service.AuthService;
import app.service.OtpService;
import app.service.ForgotPasswordService;

import lombok.RequiredArgsConstructor;



@RestController
@RequestMapping("/api/admin/auth")
@RequiredArgsConstructor
public class AdminAuthController {

    private final AuthService authService;
    private final OtpService otpService;
    private final ForgotPasswordService forgotPasswordService;
    private final SecurityContextRepository securityContextRepository;

    // Admin Login
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request) {

        LoginResponse response = authService.login(request);

        return ResponseEntity.ok(response);
    }

    // Verify OTP and Create Session
    @PostMapping("/verify-otp")
    public ResponseEntity<OtpVerificationResponse> verifyOtp(
            @Valid @RequestBody OtpVerificationRequest request,
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse) {

        OtpVerificationResponse response =
                otpService.verifyOtp(request);

        if (response.isSuccess()
                && "LOGIN_SUCCESS".equals(response.getNextStep())) {

            // Create Admin Authentication
            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(
                            request.getEmail(),
                            null,
                            List.of(
                                    new SimpleGrantedAuthority("ROLE_ADMIN")
                            )
                    );

            // Create Security Context
            SecurityContext context =
                    SecurityContextHolder.createEmptyContext();

            context.setAuthentication(authentication);
            SecurityContextHolder.setContext(context);

            // Save Authentication into HTTP Session
            securityContextRepository.saveContext(
                    context,
                    httpRequest,
                    httpResponse
            );
        }

        return ResponseEntity.ok(response);
    }

    // Resend OTP
    @PostMapping("/resend-otp")
    public ResponseEntity<ResendOtpResponse> resendOtp(
            @Valid @RequestBody ResendOtpRequest request) {

        ResendOtpResponse response =
                otpService.resendOtp(request);

        return ResponseEntity.ok(response);
    }

    // Forgot Password
    @PostMapping("/forgot-password")
    public ResponseEntity<ForgotPasswordResponse> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequest request) {

        ForgotPasswordResponse response =
                forgotPasswordService.sendForgotPasswordOtp(request);

        return ResponseEntity.ok(response);
    }

    // Change Password
    @PostMapping("/change-password")
    public ResponseEntity<ChangePasswordResponse> changePassword(
            @Valid @RequestBody ChangePasswordRequest request) {

        ChangePasswordResponse response =
                forgotPasswordService.changePassword(request);

        return ResponseEntity.ok(response);
    }
    
}
