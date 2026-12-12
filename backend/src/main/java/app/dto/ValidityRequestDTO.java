package app.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;

import com.fasterxml.jackson.annotation.JsonIgnore;

import lombok.Data;

@Data
public class ValidityRequestDTO {

    @NotNull(
        message = "Validity start date is required"
    )
    private LocalDateTime validFrom;

    @NotNull(
        message = "Validity expiry date is required"
    )
    @Future(
        message = "Expiry date must be in the future"
    )
    private LocalDateTime validUntil;

    @JsonIgnore
    @AssertTrue(
        message = "Expiry date must be after start date"
    )
    public boolean isValidityPeriodValid() {

        if (validFrom == null || validUntil == null) {

            return true;
        }

        return validUntil.isAfter(validFrom);
    }
}