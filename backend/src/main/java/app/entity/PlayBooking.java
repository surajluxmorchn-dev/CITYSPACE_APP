package app.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import lombok.Data;

@Data
public class PlayBooking {

    private String bookingId;

    @Column(name = "vendor_id")
    private String vendorId;
	
	@Column(name = "booking_date")
    private LocalDateTime bookingDate;
    private String customerName;
    private String bookingDetails;
  
    private BigDecimal amount;
    private String status;

    
}