package app.dao;

import java.util.List;

import app.entity.EventSlot;

public interface EventSlotDao {
    List<EventSlot> findAll(String vendorId, String eventId);

    EventSlot findById(String vendorId, String eventId, String slotId);

    String nextId();

    int add(String vendorId, EventSlot entity);

    int update(String vendorId, EventSlot entity);

    int delete(String vendorId, String eventId, String slotId);
    List<EventSlot> getByEventAndDate(String eventId, String date);

    EventSlot create(String eventId, EventSlot slot);

    EventSlot updateAvailability(
            String eventId,
            String slotId,
            Integer availableCapacity,
            String status
    );

}

