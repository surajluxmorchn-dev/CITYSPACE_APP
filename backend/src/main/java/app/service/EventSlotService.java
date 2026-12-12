package app.service;

import java.util.List;
import app.dto.*;
import app.entity.EventSlot;

public interface EventSlotService {
    List<EventSlotDto> list(String vendorId, String eventId);

    String add(String vendorId, String eventId, EventSlotDto dto);

    void update(String vendorId, String eventId, String recordId, EventSlotDto dto);

    void delete(String vendorId, String eventId, String recordId);
    String save(String vendorId, String eventId, String recordId, EventSlotDto dto);
    List<EventSlot> getByEventAndDate(String eventId, String date);
    EventSlot create(String eventId, EventSlot slot);
    EventSlot updateAvailability(
            String eventId,
            String slotId,
            Integer availableCapacity,
            String status);
}

