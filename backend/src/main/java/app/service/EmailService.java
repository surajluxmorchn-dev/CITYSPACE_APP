package app.service;

public interface EmailService {

    // ADMIN OTP

    void sendOtpEmail(
            String email,
            String otp,
            String purpose
    );

    // VENDOR OTP

    void sendOtpVendor(String email, String otp);

    void sendOtpEmailVendor(String toEmail, String otp);

    void sendPasswordResetEmailVendor(
            String toEmail,
            String otp
    );

    // USER OTP

    void sendOtpuser(String email, String otp);

    void sendPasswordResetOtpuser(
            String email,
            String otp
    );

    // COMMON OTP

    void sendOtp(String email, String otp);

    void sendPasswordResetOtp(String email, String otp);
}