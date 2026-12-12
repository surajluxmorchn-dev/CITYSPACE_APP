
package app.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class LoginRequest {

    @NotBlank(message = "Email ID is required")
    @Email(message = "Please enter a valid email address")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 8, message = "Password must contain at least 8 characters")
    @Pattern(
        regexp = ".*[A-Z].*",
        message = "Password must contain at least one uppercase letter"
    )
    @Pattern(
        regexp = ".*[a-z].*",
        message = "Password must contain at least one lowercase letter"
    )
    @Pattern(
        regexp = ".*[^a-zA-Z0-9\\s].*",
        message = "Password must contain at least one special character"
    )
    private String password;
    private boolean rememberMe;

    public LoginRequest() {
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public boolean isRememberMe() {
        return rememberMe;
    }

    public void setRememberMe(boolean rememberMe) {
        this.rememberMe = rememberMe;
    }
}
