
package app.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import app.dao.EventTicketTypeDao;
import app.dto.EventTicketTypeResponseDto;
import app.entity.EventTicketType;
import app.service.EventTicketTypeService;

@Service
public class EventTicketTypeServiceImpl implements EventTicketTypeService {

    private final EventTicketTypeDao eventTicketTypeDao;

    public EventTicketTypeServiceImpl(EventTicketTypeDao eventTicketTypeDao) {
        this.eventTicketTypeDao = eventTicketTypeDao;
    }

    @Override
    public List<EventTicketTypeResponseDto> getTicketTypesByEventId(String eventId) {

        List<EventTicketType> ticketTypes =
                eventTicketTypeDao.getTicketTypesByEventId(eventId);

        return ticketTypes.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    private EventTicketTypeResponseDto convertToDto(EventTicketType ticketType) {

        EventTicketTypeResponseDto dto = new EventTicketTypeResponseDto();

        dto.setTicketTypeId(ticketType.getTicketTypeId());
        dto.setEventId(ticketType.getEventId());
        dto.setTicketName(ticketType.getTicketName());
        dto.setTicketPrice(ticketType.getTicketPrice());
        dto.setTotalQuantity(ticketType.getTotalQuantity());
        dto.setAvailableQuantity(ticketType.getAvailableQuantity());
        dto.setDescription(ticketType.getDescription());

        return dto;
    }
}
