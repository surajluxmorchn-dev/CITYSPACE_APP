
package app.service;

import app.dto.OtpVerificationRequest;
import app.dto.OtpVerificationResponse;
import app.dto.ResendOtpRequest;
import app.dto.ResendOtpResponse;

public interface OtpService {

    boolean generateAndSendOtp(Long adminId, String email, String purpose);

    OtpVerificationResponse verifyOtp(OtpVerificationRequest request);

    ResendOtpResponse resendOtp(ResendOtpRequest request);
}
