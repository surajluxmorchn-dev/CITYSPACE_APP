
package app.dao;

import java.util.List;

import app.entity.EventTicketType;

public interface EventTicketTypeDao {

    List<EventTicketType> getTicketTypesByEventId(String eventId);

    EventTicketType getTicketTypeById(String string);

    boolean reduceAvailableQuantity(String ticketTypeId, Integer quantity);

}
