
package app.dto;

import java.math.BigDecimal;

import lombok.Data;

@Data
public class ActivityBookingRequest {

    private String userId;
    private String activityId;
    private String vendorId;
    private String bookingDate;
    private String slotId;
    private String ticketCategoryId;
    private int numberOfGuests;

    private String attendeeName;
    private String attendeeEmail;
    private String attendeePhone;

    private String specialRequests;
    private String promoCode;

    private String paymentMethod;
    private String paymentApp;
    private String upiId;

    private BigDecimal totalAmount;

   

  
}
