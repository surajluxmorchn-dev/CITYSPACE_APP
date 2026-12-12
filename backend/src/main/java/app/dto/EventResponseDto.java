package app.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

@Data
public class EventResponseDto {

    private String id;
    private String categoryId;
    private String categoryName;
    private String eventName;
    private String eventLocation;
    private String eventDate;
    private List<String> eventImage;
    private String eventTime;
    private BigDecimal price;
    private Double latitude;
    private Double longitude;
    private String eventDescription;
    private String status;
    private LocalDateTime createdAt;
    private String createdBy;
    private LocalDateTime updatedAt;
    private String updatedBy;
    private String playVenueId;

}