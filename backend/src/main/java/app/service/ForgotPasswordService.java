
package app.service;

import app.dto.ForgotPasswordRequest;
import app.dto.ForgotPasswordResponse;
import app.dto.ChangePasswordRequest;
import app.dto.ChangePasswordResponse;

public interface ForgotPasswordService {

    ForgotPasswordResponse sendForgotPasswordOtp(
            ForgotPasswordRequest request);

    ChangePasswordResponse changePassword(
            ChangePasswordRequest request);
}
