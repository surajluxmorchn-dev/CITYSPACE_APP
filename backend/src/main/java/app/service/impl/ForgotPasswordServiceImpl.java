
package app.service.impl;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import app.dao.AdminDao;
import app.dao.AdminPasswordResetTokendao;
import app.dto.ForgotPasswordRequest;
import app.dto.ForgotPasswordResponse;
import app.dto.ChangePasswordRequest;
import app.dto.ChangePasswordResponse;
import app.entity.Admin;
import app.entity.AdminPasswordResetToken;
import app.service.ForgotPasswordService;
import app.service.OtpService;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ForgotPasswordServiceImpl
        implements ForgotPasswordService {

    private final AdminDao adminDAO;
    private final AdminPasswordResetTokendao resetTokenDAO;
    private final OtpService otpService;
    private final PasswordEncoder passwordEncoder;

    @Override
    public ForgotPasswordResponse sendForgotPasswordOtp(
            ForgotPasswordRequest request) {

        Optional<Admin> adminOptional =
                adminDAO.findByEmail(request.getEmail());

        if (adminOptional.isEmpty()) {
            return new ForgotPasswordResponse(
                    false,
                    "If the account exists, an OTP will be sent.",
                    null, 0, 5);
        }

        Admin admin = adminOptional.get();

        if (!"ACTIVE".equalsIgnoreCase(admin.getStatus())) {
            return new ForgotPasswordResponse(
                    false,
                    "If the account exists, an OTP will be sent.",
                    null, 0, 5);
        }

        boolean sent = otpService.generateAndSendOtp(
                admin.getAdminId(),
                admin.getEmail(),
                "FORGOT_PASSWORD");

        return new ForgotPasswordResponse(
                sent,
                "If the account exists, an OTP will be sent.",
                null, 30, 5);
    }

    @Override
    @Transactional
    public ChangePasswordResponse changePassword(
            ChangePasswordRequest request) {

        // Step 1: Find Admin
        Optional<Admin> adminOptional =
                adminDAO.findByEmail(request.getEmail());

        if (adminOptional.isEmpty()) {
            return new ChangePasswordResponse(
                    false, "Invalid password reset request", false);
        }

        Admin admin = adminOptional.get();

        // Step 2: Find latest unused reset token
        Optional<AdminPasswordResetToken> tokenOptional =
                resetTokenDAO.findLatestToken(admin.getAdminId());

        if (tokenOptional.isEmpty()) {
            return new ChangePasswordResponse(
                    false, "Invalid or expired reset token", false);
        }

        AdminPasswordResetToken savedToken = tokenOptional.get();

        // Step 3: Check token expiry and usage
        if (Boolean.TRUE.equals(savedToken.getUsed())
                || !LocalDateTime.now().isBefore(
                        savedToken.getExpiryTime())) {

            return new ChangePasswordResponse(
                    false,
                    "Reset token expired. Verify OTP again.",
                    false);
        }

        // Step 4: Verify reset token
        if (!passwordEncoder.matches(
                request.getResetToken(),
                savedToken.getTokenHash())) {

            return new ChangePasswordResponse(
                    false, "Invalid reset token", false);
        }

        // Step 5: Encode new password
        String encodedPassword =
                passwordEncoder.encode(request.getNewPassword());

        // Step 6: Update password in database
        boolean updated = adminDAO.updatePassword(
                admin.getAdminId(), encodedPassword);

        if (!updated) {
            return new ChangePasswordResponse(
                    false, "Unable to update password", false);
        }

        // Step 7: Mark reset token as used
        resetTokenDAO.markTokenAsUsed(savedToken.getTokenId());

        // Step 8: Invalidate all previous reset tokens
        resetTokenDAO.invalidatePreviousTokens(admin.getAdminId());

        return new ChangePasswordResponse(
                true,
                "Password changed successfully",
                false);
    }
}
