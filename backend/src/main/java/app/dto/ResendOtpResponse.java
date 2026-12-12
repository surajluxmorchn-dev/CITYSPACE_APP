
package app.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ResendOtpResponse {

    private boolean success;
    private String message;
    private int resendAfterSeconds;
    private int otpExpiryMinutes;

}
