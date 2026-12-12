
package app.dto;

import java.util.List;

public class EventBookingRequestDto {

    private Long eventId;
    private String ticketTypeId;
    private Integer ticketQuantity;
    private List<BookingAttendeeRequestDto> attendees;

    public Long getEventId() {
        return eventId;
    }

    public void setEventId(Long eventId) {
        this.eventId = eventId;
    }

    public String getTicketTypeId() {
        return ticketTypeId;
    }

    public void setTicketTypeId(String ticketTypeId) {
        this.ticketTypeId = ticketTypeId;
    }

    public Integer getTicketQuantity() {
        return ticketQuantity;
    }

    public void setTicketQuantity(Integer ticketQuantity) {
        this.ticketQuantity = ticketQuantity;
    }

    public List<BookingAttendeeRequestDto> getAttendees() {
        return attendees;
    }

    public void setAttendees(List<BookingAttendeeRequestDto> attendees) {
        this.attendees = attendees;
    }
}
