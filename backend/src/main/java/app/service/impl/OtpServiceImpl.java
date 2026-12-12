package app.service.impl;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import app.dao.AdminDao;
import app.dao.AdminOtpDao;
import app.dao.AdminPasswordResetTokendao;

import app.dto.OtpVerificationRequest;
import app.dto.OtpVerificationResponse;
import app.dto.ResendOtpRequest;
import app.dto.ResendOtpResponse;

import app.entity.Admin;
import app.entity.AdminOtp;
import app.entity.AdminPasswordResetToken;

import app.service.EmailService;
import app.service.OtpService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OtpServiceImpl implements OtpService {

    private final AdminOtpDao adminOtpDAO;

    private final AdminDao adminDAO;

    private final AdminPasswordResetTokendao resetTokenDAO;

    private final EmailService emailService;

    private final PasswordEncoder passwordEncoder;

    private final SecureRandom secureRandom =
            new SecureRandom();

    // OTP CONFIGURATION

    private static final String LOGIN = "LOGIN";

    private static final String FORGOT_PASSWORD =
            "FORGOT_PASSWORD";

    private static final int OTP_EXPIRY_MINUTES = 5;

    private static final int OTP_COOLDOWN_SECONDS = 30;

    private static final int RESET_TOKEN_EXPIRY_MINUTES = 10;

    // ==================================================
    // GENERATE AND SEND OTP
    // ==================================================

    @Override
    @Transactional
    public boolean generateAndSendOtp(
            Long adminId,
            String email,
            String purpose) {

        validatePurpose(purpose);

        if (adminId == null) {

            throw new IllegalArgumentException(
                    "Admin ID is required"
            );
        }

        if (email == null || email.isBlank()) {

            throw new IllegalArgumentException(
                    "Email is required"
            );
        }

        LocalDateTime currentTime =
                LocalDateTime.now();

        // GENERATE SIX-DIGIT OTP

        String otp = String.format(
                Locale.ROOT,
                "%06d",
                secureRandom.nextInt(1_000_000)
        );

        // INVALIDATE PREVIOUS OTP

        adminOtpDAO.invalidatePreviousOtp(
                adminId,
                purpose
        );

        // CREATE OTP RECORD

        AdminOtp adminOtp = new AdminOtp();

        adminOtp.setAdminId(adminId);

        adminOtp.setOtpHash(
                passwordEncoder.encode(otp)
        );

        adminOtp.setPurpose(purpose);

        adminOtp.setExpiryTime(
                currentTime.plusMinutes(
                        OTP_EXPIRY_MINUTES
                )
        );

        adminOtp.setUsed(false);

        adminOtp.setCreatedAt(currentTime);

        // SAVE OTP IN DATABASE

        boolean saved =
                adminOtpDAO.saveOtp(adminOtp);

        if (!saved) {

            throw new IllegalStateException(
                    "Unable to save OTP"
            );
        }

        // SEND OTP EMAIL

        emailService.sendOtpEmail(email, otp, purpose);
        return true;
    }

    // ==================================================
    // VERIFY OTP
    // ==================================================

    @Override
    @Transactional
    public OtpVerificationResponse verifyOtp(
            OtpVerificationRequest request) {

        // VALIDATE REQUEST

        if (request == null) {

            return failureResponse(
                    "OTP verification request is required"
            );
        }

        if (request.getEmail() == null
                || request.getEmail().isBlank()) {

            return failureResponse(
                    "Email is required"
            );
        }

        if (request.getOtp() == null
                || !request.getOtp().matches("^[0-9]{6}$")) {

            return failureResponse(
                    "Enter a valid six-digit OTP"
            );
        }

        String purpose = request.getPurpose();

        if (!isValidPurpose(purpose)) {

            return failureResponse(
                    "Invalid OTP purpose"
            );
        }

        String email =
                normalizeEmail(request.getEmail());

        // FIND ADMIN

        Optional<Admin> adminOptional =
                adminDAO.findByEmail(email);

        if (adminOptional.isEmpty()) {

            return failureResponse(
                    "Invalid OTP"
            );
        }

        Admin admin = adminOptional.get();

        // CHECK ADMIN STATUS

        if (!"ACTIVE".equalsIgnoreCase(
                admin.getStatus())) {

            return failureResponse(
                    "Invalid or expired OTP"
            );
        }

        Long adminId = admin.getAdminId();

        // GET LATEST OTP

        Optional<AdminOtp> otpOptional =
                adminOtpDAO.findLatestOtp(
                        adminId,
                        purpose
                );

        if (otpOptional.isEmpty()) {

            return failureResponse(
                    "Invalid or expired OTP"
            );
        }

        AdminOtp savedOtp = otpOptional.get();

        LocalDateTime currentTime =
                LocalDateTime.now();

        // CHECK OTP USED STATUS

        if (!Boolean.FALSE.equals(savedOtp.getUsed())) {

            return failureResponse(
                    "OTP has already been used"
            );
        }

        // CHECK OTP EXPIRATION

        if (savedOtp.getExpiryTime() == null
                || !currentTime.isBefore(
                        savedOtp.getExpiryTime())) {

            return failureResponse(
                    "OTP expired. Please resend OTP."
            );
        }

        // CHECK OTP PURPOSE

        if (!purpose.equals(savedOtp.getPurpose())) {

            return failureResponse(
                    "Invalid OTP purpose"
            );
        }

        // VERIFY HASHED OTP

        if (savedOtp.getOtpHash() == null
                || !passwordEncoder.matches(
                        request.getOtp(),
                        savedOtp.getOtpHash())) {

            return failureResponse(
                    "Invalid OTP"
            );
        }

        // FORGOT PASSWORD OTP VERIFICATION

        if (FORGOT_PASSWORD.equals(purpose)) {

            return generatePasswordResetToken(
                    adminId,
                    savedOtp.getOtpId()
            );
        }

        // LOGIN OTP VERIFICATION

        if (LOGIN.equals(purpose)) {

            adminOtpDAO.markOtpAsUsed(
                    savedOtp.getOtpId()
            );

            return new OtpVerificationResponse(
                    true,
                    "OTP verified successfully",
                    "LOGIN_SUCCESS"
            );
        }

        return failureResponse(
                "Invalid OTP purpose"
        );
    }

    // ==================================================
    // GENERATE PASSWORD RESET TOKEN
    // ==================================================

    private OtpVerificationResponse
            generatePasswordResetToken(
                    Long adminId,
                    Long otpId) {

        // GENERATE SECURE RANDOM TOKEN

        byte[] randomBytes = new byte[32];

        secureRandom.nextBytes(randomBytes);

        String resetToken =
                HexFormat.of().formatHex(randomBytes);

        // INVALIDATE PREVIOUS RESET TOKENS

        resetTokenDAO.invalidatePreviousTokens(
                adminId
        );

        // CREATE PASSWORD RESET TOKEN RECORD

        AdminPasswordResetToken token =
                new AdminPasswordResetToken();

        token.setAdminId(adminId);

        token.setTokenHash(
                passwordEncoder.encode(resetToken)
        );

        token.setExpiryTime(
                LocalDateTime.now().plusMinutes(
                        RESET_TOKEN_EXPIRY_MINUTES
                )
        );

        token.setUsed(false);

        // SAVE TOKEN

        boolean tokenSaved =
                resetTokenDAO.saveToken(token);

        if (!tokenSaved) {

            throw new IllegalStateException(
                    "Unable to create password reset token"
            );
        }

        // MARK OTP AS USED

        adminOtpDAO.markOtpAsUsed(otpId);

        // RETURN RESET TOKEN TO CLIENT

        return new OtpVerificationResponse(
                true,
                "OTP verified successfully",
                "RESET_PASSWORD",
                resetToken
        );
    }

    // ==================================================
    // RESEND OTP
    // ==================================================

    @Override
    @Transactional
    public ResendOtpResponse resendOtp(
            ResendOtpRequest request) {

        // VALIDATE REQUEST

        if (request == null
                || request.getEmail() == null
                || request.getEmail().isBlank()) {

            return new ResendOtpResponse(
                    false,
                    "Email is required",
                    0,
                    OTP_EXPIRY_MINUTES
            );
        }

        String purpose = request.getPurpose();

        if (!isValidPurpose(purpose)) {

            return new ResendOtpResponse(
                    false,
                    "Invalid OTP purpose",
                    0,
                    OTP_EXPIRY_MINUTES
            );
        }

        String email =
                normalizeEmail(request.getEmail());

        // FIND ADMIN

        Optional<Admin> adminOptional =
                adminDAO.findByEmail(email);

        if (adminOptional.isEmpty()) {

            return new ResendOtpResponse(
                    false,
                    "Unable to resend OTP",
                    0,
                    OTP_EXPIRY_MINUTES
            );
        }

        Admin admin = adminOptional.get();

        // CHECK ADMIN STATUS

        if (!"ACTIVE".equalsIgnoreCase(
                admin.getStatus())) {

            return new ResendOtpResponse(
                    false,
                    "Unable to resend OTP",
                    0,
                    OTP_EXPIRY_MINUTES
            );
        }

        Long adminId = admin.getAdminId();

        // GET LATEST OTP FOR COOLDOWN

        Optional<AdminOtp> latestOtp =
                adminOtpDAO.findLatestOtpForCooldown(
                        adminId,
                        purpose
                );

        // REQUIRE AN EXISTING OTP CHALLENGE

        if (latestOtp.isEmpty()
                || latestOtp.get().getCreatedAt() == null
                || !Boolean.FALSE.equals(
                        latestOtp.get().getUsed())) {

            return new ResendOtpResponse(
                    false,
                    "Please initiate a new OTP request",
                    0,
                    OTP_EXPIRY_MINUTES
            );
        }

        LocalDateTime currentTime =
                LocalDateTime.now();

        LocalDateTime nextAllowedTime =
                latestOtp.get()
                        .getCreatedAt()
                        .plusSeconds(OTP_COOLDOWN_SECONDS);

        // CHECK RESEND COOLDOWN

        if (currentTime.isBefore(nextAllowedTime)) {

            long remainingMillis =
                    Duration.between(
                            currentTime,
                            nextAllowedTime
                    ).toMillis();

            int remainingSeconds =
                    (int) Math.max(
                            1,
                            (remainingMillis + 999) / 1000
                    );

            return new ResendOtpResponse(
                    false,
                    "Please wait before requesting another OTP",
                    remainingSeconds,
                    OTP_EXPIRY_MINUTES
            );
        }

        // GENERATE AND SEND NEW OTP

        boolean sent = generateAndSendOtp(
                adminId,
                admin.getEmail(),
                purpose
        );

        return new ResendOtpResponse(
                sent,
                sent
                        ? "OTP sent successfully"
                        : "Unable to send OTP",
                sent ? OTP_COOLDOWN_SECONDS : 0,
                OTP_EXPIRY_MINUTES
        );
    }

    // ==================================================
    // VALIDATE OTP PURPOSE
    // ==================================================

    private void validatePurpose(String purpose) {

        if (!isValidPurpose(purpose)) {

            throw new IllegalArgumentException(
                    "Invalid OTP purpose"
            );
        }
    }

    private boolean isValidPurpose(String purpose) {

        return LOGIN.equals(purpose)
                || FORGOT_PASSWORD.equals(purpose);
    }

    // ==================================================
    // NORMALIZE EMAIL
    // ==================================================

    private String normalizeEmail(String email) {

        return email.trim()
                    .toLowerCase(Locale.ROOT);
    }

    // ==================================================
    // COMMON FAILURE RESPONSE
    // ==================================================

    private OtpVerificationResponse failureResponse(
            String message) {

        return new OtpVerificationResponse(
                false,
                message,
                null
        );
    }
}