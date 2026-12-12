
package app.service;

import java.util.List;

import app.dto.EventTicketTypeResponseDto;

public interface EventTicketTypeService {

    List<EventTicketTypeResponseDto> getTicketTypesByEventId(String eventId);

}
