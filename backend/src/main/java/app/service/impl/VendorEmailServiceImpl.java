
package app.service.impl;

import org.springframework.beans.factory.annotation.Value;

import org.springframework.mail.MailPreparationException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;

import org.springframework.stereotype.Service;

import app.dto.VendorEmailDto;
import app.dto.EmailResponseDto;

import app.service.VendorEmailService;
import app.util.VendorEmailTemplate;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Service
public class VendorEmailServiceImpl
        implements VendorEmailService {

    private final JavaMailSender mailSender;

    private final VendorEmailTemplate emailTemplate;

    @Value("${spring.mail.username}")
    private String senderEmail;

    @Value("${cityspace.company.name:CitySpace}")
    private String companyName;

    @Value("${cityspace.support.email:${spring.mail.username}}")
    private String supportEmail;

    // ======================================
    // CONSTRUCTOR INJECTION
    // ======================================

    public VendorEmailServiceImpl(
            JavaMailSender mailSender,
            VendorEmailTemplate emailTemplate) {

        this.mailSender = mailSender;
        this.emailTemplate = emailTemplate;
    }

    // ======================================
    // SEND BLOCK EMAIL
    // ======================================

    @Override
    public EmailResponseDto sendBlockEmail(
            VendorEmailDto dto) {

        validateDates(dto);

        if (dto.getBlockReason() == null
                || dto.getBlockReason().isBlank()) {

            throw new IllegalArgumentException(
                    "Block reason is required"
            );
        }

        String subject =
                companyName
                + " - Vendor Account Suspension";

        String htmlContent =
                emailTemplate.blockEmail(
                        dto,
                        companyName,
                        supportEmail
                );

        sendEmail(
                dto.getVendorEmail(),
                subject,
                htmlContent
        );

        return new EmailResponseDto(
                true,
                "Block email sent successfully",
                dto.getVendorId(),
                dto.getVendorEmail()
        );
    }

    // ======================================
    // SEND UNBLOCK EMAIL
    // ======================================

    @Override
    public EmailResponseDto sendUnblockEmail(
            VendorEmailDto dto) {

        validateDates(dto);

        if (dto.getUnblockedDate() == null) {

            throw new IllegalArgumentException(
                    "Unblocked date is required"
            );
        }

        if (dto.getUnblockedDate()
                .isBefore(dto.getBlockStartDate())) {

            throw new IllegalArgumentException(
                    "Unblocked date cannot precede "
                    + "block start date"
            );
        }

        String subject =
                companyName
                + " - Vendor Account Reactivation";

        String htmlContent =
                emailTemplate.unblockEmail(
                        dto,
                        companyName,
                        supportEmail
                );

        sendEmail(
                dto.getVendorEmail(),
                subject,
                htmlContent
        );

        return new EmailResponseDto(
                true,
                "Unblock email sent successfully",
                dto.getVendorId(),
                dto.getVendorEmail()
        );
    }

    // ======================================
    // COMMON EMAIL SENDING METHOD
    // ======================================

    private void sendEmail(
            String recipient,
            String subject,
            String htmlContent) {

        try {

            MimeMessage message =
                    mailSender.createMimeMessage();

            MimeMessageHelper helper =
                    new MimeMessageHelper(
                            message,
                            false,
                            "UTF-8"
                    );

            // Sender email address

            helper.setFrom(senderEmail);

            // Receiver email address

            helper.setTo(recipient);

            // Support email address

            helper.setReplyTo(supportEmail);

            // Email subject

            helper.setSubject(subject);

            // HTML email content

            helper.setText(htmlContent, true);

            // Send email using Gmail SMTP

            mailSender.send(message);

        } catch (MessagingException e) {

            throw new MailPreparationException(
                    "Unable to prepare vendor email",
                    e
            );
        }
    }

    // ======================================
    // VALIDATE DATES
    // ======================================

    private void validateDates(
            VendorEmailDto dto) {

        if (dto.getBlockStartDate() == null) {

            throw new IllegalArgumentException(
                    "Block start date is required"
            );
        }

        if (dto.getBlockEndDate() != null
                && !dto.getBlockEndDate()
                       .isAfter(dto.getBlockStartDate())) {

            throw new IllegalArgumentException(
                    "Block end date must be "
                    + "after block start date"
            );
        }
    }
}
