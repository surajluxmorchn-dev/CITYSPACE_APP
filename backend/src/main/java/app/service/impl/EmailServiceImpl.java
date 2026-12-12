package app.service.impl;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import app.service.EmailService;

@Service
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;

    private final String fromEmail;

    // CONSTRUCTOR INJECTION

    public EmailServiceImpl(
            JavaMailSender mailSender,
            @Value("${spring.mail.username}") String fromEmail) {

        this.mailSender = mailSender;
        this.fromEmail = fromEmail;
    }

    // ==================================================
    // ADMIN - LOGIN AND PASSWORD RESET OTP
    // ==================================================

    @Override
    public void sendOtpEmail(
            String email,
            String otp,
            String purpose) {

        String subject;
        String text;

        if ("LOGIN".equals(purpose)) {

            subject = "CitySpace - Admin Login OTP";

            text = "Dear Admin,\n\n"
                    + "Your CitySpace login OTP is: "
                    + otp + "\n\n"
                    + "This OTP is valid for 5 minutes.\n"
                    + "Please do not share this OTP with anyone.\n\n"
                    + "If you did not request this OTP, "
                    + "please ignore this email.\n\n"
                    + "Regards,\n"
                    + "CitySpace Team";

        } else if ("FORGOT_PASSWORD".equals(purpose)) {

            subject = "CitySpace - Admin Password Reset OTP";

            text = "Dear Admin,\n\n"
                    + "We received a request to reset your "
                    + "CitySpace admin account password.\n\n"
                    + "Your password reset OTP is: "
                    + otp + "\n\n"
                    + "This OTP is valid for 5 minutes.\n"
                    + "Please do not share this OTP with anyone.\n\n"
                    + "If you did not request a password reset, "
                    + "please ignore this email.\n\n"
                    + "Regards,\n"
                    + "CitySpace Team";

        } else {

            throw new IllegalArgumentException(
                    "Invalid OTP purpose"
            );
        }

        sendMessage(email, subject, text);
    }

    // ==================================================
    // VENDOR - SEND OTP
    // ==================================================

    @Override
    public void sendOtpVendor(
            String email,
            String otp) {

        sendOtpEmailVendor(email, otp);
    }

    // ==================================================
    // VENDOR - EMAIL VERIFICATION OTP
    // ==================================================

    @Override
    public void sendOtpEmailVendor(
            String toEmail,
            String otp) {

        String subject =
                "CitySpace - Email Verification OTP";

        String text =
                "Dear Vendor,\n\n"
                + "Thank you for registering with CitySpace.\n\n"
                + "Your email verification OTP is: "
                + otp + "\n\n"
                + "Please use this OTP before it expires.\n"
                + "Please do not share this OTP with anyone.\n\n"
                + "Regards,\n"
                + "CitySpace Team";

        sendMessage(toEmail, subject, text);
    }

    // ==================================================
    // VENDOR - PASSWORD RESET OTP
    // ==================================================

    @Override
    public void sendPasswordResetEmailVendor(
            String toEmail,
            String otp) {

        String subject =
                "CitySpace - Password Reset OTP";

        String text =
                "Dear Vendor,\n\n"
                + "We received a request to reset your "
                + "CitySpace account password.\n\n"
                + "Your 6-digit password reset OTP is: "
                + otp + "\n\n"
                + "Please use this OTP before it expires.\n"
                + "Enter this OTP in the application "
                + "to complete the password reset.\n\n"
                + "Please do not share this OTP with anyone.\n\n"
                + "If you did not request a password reset, "
                + "please ignore this email.\n\n"
                + "Regards,\n"
                + "CitySpace Team";

        sendMessage(toEmail, subject, text);
    }

    // ==================================================
    // USER - EMAIL VERIFICATION OTP
    // ==================================================

    @Override
    public void sendOtpuser(
            String email,
            String otp) {

        sendOtp(email, otp);
    }

    // ==================================================
    // USER - PASSWORD RESET OTP
    // ==================================================

    @Override
    public void sendPasswordResetOtpuser(
            String email,
            String otp) {

        sendPasswordResetOtp(email, otp);
    }

    // ==================================================
    // COMMON - EMAIL VERIFICATION AND LOGIN OTP
    // ==================================================

    @Override
    public void sendOtp(
            String email,
            String otp) {

        String subject =
                "CitySpace - Verification OTP";

        String text =
                "Dear User,\n\n"
                + "Your CitySpace verification OTP is: "
                + otp + "\n\n"
                + "Please use this OTP to verify your "
                + "email or complete your sign-in.\n\n"
                + "Please do not share this OTP with anyone.\n\n"
                + "Regards,\n"
                + "CitySpace Team";

        sendMessage(email, subject, text);
    }

    // ==================================================
    // COMMON - PASSWORD RESET OTP
    // ==================================================

    @Override
    public void sendPasswordResetOtp(
            String email,
            String otp) {

        String subject =
                "CitySpace - Password Reset OTP";

        String text =
                "Dear User,\n\n"
                + "We received a request to reset your "
                + "CitySpace account password.\n\n"
                + "Your password reset OTP is: "
                + otp + "\n\n"
                + "Please use this OTP before it expires.\n"
                + "Please do not share this OTP with anyone.\n\n"
                + "If you did not request a password reset, "
                + "please ignore this email.\n\n"
                + "Regards,\n"
                + "CitySpace Team";

        sendMessage(email, subject, text);
    }

    // ==================================================
    // COMMON EMAIL SENDING METHOD
    // ==================================================

    private void sendMessage(
            String email,
            String subject,
            String text) {

        if (email == null || email.isBlank()) {

            throw new IllegalArgumentException(
                    "Recipient email is required"
            );
        }

        SimpleMailMessage message =
                new SimpleMailMessage();

        message.setFrom(fromEmail);

        message.setTo(email.trim());

        message.setSubject(subject);

        message.setText(text);

        mailSender.send(message);
    }
}