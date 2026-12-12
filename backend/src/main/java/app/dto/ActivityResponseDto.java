package app.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import lombok.Data;

@Data
public class ActivityResponseDto {

    private String id;
    private String vendorId;
    private String name;
    private String category;
    private String description;
    private String venue;
    private String location;
    private String locationType;
    private String meetingPoint;
    private BigDecimal price;
    private LocalDate date;
    private String day;
    private String image;

    // Additional fields
    private BigDecimal rating;
    private Integer reviewCount;
    private String tags;
    private BigDecimal distance;
    private String duration;
    private Integer minParticipants;
    private Integer maxParticipants;
    private Integer days;
    private String badge;
    private String badgeColor;

    }