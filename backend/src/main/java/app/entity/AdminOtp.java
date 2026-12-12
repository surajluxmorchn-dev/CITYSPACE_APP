package app.entity;

import java.time.LocalDateTime;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class AdminOtp {

    private Long otpId;

    private Long adminId;

    private String otpHash;

    private String purpose;

    private LocalDateTime expiryTime;

    private Boolean used = false;

    private LocalDateTime createdAt;
}