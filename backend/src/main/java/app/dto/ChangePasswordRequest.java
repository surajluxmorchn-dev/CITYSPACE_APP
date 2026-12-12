
package app.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ChangePasswordRequest {

    @NotBlank(message = "Email is required")
    @Email(message = "Enter a valid email address")
    private String email;

    @NotBlank(message = "Reset token is required")
    private String resetToken;

    @NotBlank(message = "New password is required")
    @Size(min = 8, message = "Password must contain at least 8 characters")
    @Pattern(regexp = ".*[A-Z].*",
            message = "At least one uppercase letter is required")
    @Pattern(regexp = ".*[a-z].*",
            message = "At least one lowercase letter is required")
    @Pattern(regexp = ".*[0-9].*",
            message = "At least one number is required")
    @Pattern(regexp = ".*[^a-zA-Z0-9].*",
            message = "At least one special character is required")
    private String newPassword;

    @NotBlank(message = "Confirm password is required")
    private String confirmNewPassword;

    private boolean logoutOtherDevices;

    @AssertTrue(message = "Passwords do not match")
    public boolean isPasswordMatching() {
        return newPassword != null
                && newPassword.equals(confirmNewPassword);
    }
}
