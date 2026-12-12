package app.dto;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class AdminUserResponse {
	private String userId;
	private String userName;
	private String email;
    private String userLocation;
	private Long phoneno;
	private String status;
	private LocalDateTime createdAt;
	
	private Long totalBookings;
	private Long totalPayments;
	
}
