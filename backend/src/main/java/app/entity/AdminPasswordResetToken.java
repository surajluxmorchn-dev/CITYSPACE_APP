
package app.entity;

import java.time.LocalDateTime;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class AdminPasswordResetToken {

    private Long tokenId;
    private Long adminId;
    private String tokenHash;
    private LocalDateTime expiryTime;
    private Boolean used;
    private LocalDateTime createdAt;

}
