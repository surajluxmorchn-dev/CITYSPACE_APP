
package app.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ResendOtpRequest {

    @NotBlank(message = "Email is required")
    @Email(message = "Please enter a valid email address")
    private String email;

    @NotBlank(message = "OTP purpose is required")
    @Pattern(
        regexp = "^(LOGIN|FORGOT_PASSWORD)$",
        message = "Invalid OTP purpose"
    )
    private String purpose;

}
