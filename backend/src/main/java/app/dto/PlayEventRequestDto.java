package app.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
@Data
public class PlayEventRequestDto {

    private String categoryId;

    @Size(max = 100)
    private String categoryName;

    @NotBlank(message = "Event name is required")
    @Size(max = 150)
    private String eventName;

    @NotBlank(message = "Event location is required")
    @Size(max = 255)
    private String eventLocation;

    @NotBlank(message = "Event date is required")
    private String eventDate;

    private String eventImage;
    private String eventTime;

    @NotNull(message = "Event price is required")
    @DecimalMin(value = "0.00")
    private BigDecimal price;

    private Double latitude;
    private Double longitude;

    @Size(max = 2000)
    private String eventDescription;

    private String status;
    private String createdBy;
    private String updatedBy;
    private String playVenueId;

   
}