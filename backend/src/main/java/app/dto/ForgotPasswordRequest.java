
package app.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ForgotPasswordRequest {

    @NotBlank(message = "Email ID is required")
    @Email(message = "Please enter a valid email address")
    private String email;

}
