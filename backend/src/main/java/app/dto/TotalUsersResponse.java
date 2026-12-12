
package app.dto;

import java.time.LocalDateTime;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class TotalUsersResponse {

    private String userId;
    private String userName;
    private String email;
    private String userLocation;
    private Long phoneno;
    private String status;
    private LocalDateTime createdAt;
    private String role;
}
