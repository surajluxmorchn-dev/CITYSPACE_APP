package app.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class OtpVerificationResponse {

    private boolean success;

    private String message;

    private String nextStep;

    private String resetToken;

    // OTP VERIFICATION RESPONSE

    public OtpVerificationResponse(
            boolean success,
            String message,
            String nextStep) {

        this.success = success;

        this.message = message;

        this.nextStep = nextStep;
    }

    // PASSWORD RESET TOKEN RESPONSE

    public OtpVerificationResponse(
            boolean success,
            String message,
            String nextStep,
            String resetToken) {

        this.success = success;

        this.message = message;

        this.nextStep = nextStep;

        this.resetToken = resetToken;
    }
}