package app.dto;

import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AdminBookingDetailResponse extends AdminBookingRowResponse {

    private String userEmail;
    private String vendorId;
    private String subjectId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String updatedBy;
}