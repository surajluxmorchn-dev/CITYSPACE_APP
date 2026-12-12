package app.dao;

import java.util.List;
import app.entity.*;
import app.dto.*;

public interface EventArtistDao {
    List<EventArtist> findAll(String vendorId, String eventId);

    EventArtist findById(String vendorId, String eventId, Long id);

    int add(String vendorId, EventArtist entity);

    int update(String vendorId, EventArtist entity);

    int delete(String vendorId, String eventId, Long id);

    List<EventArtist> getAll();

    List<EventArtist> getByEventId(String eventId);

    EventArtist getById(Long id);

    String create(EventArtist artist);

    String update(Long id, EventArtist artist);

    String delete(Long id);
}

