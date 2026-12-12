package app.entity;

import java.math.BigDecimal;
import java.time.LocalDate;

import lombok.Data;

@Data
public class PlayTimeSlot {

    private Long id;
    private String vendorId;
    private String venueId;
    private LocalDate slotDate;
    private String slotTiming;
    private BigDecimal price;
    private String availability;

    
}