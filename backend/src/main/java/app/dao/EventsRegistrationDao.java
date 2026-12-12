package app.dao;

import java.util.List;
import java.util.Optional;

import app.entity.EventsRegistrationEntity;

public interface EventsRegistrationDao {

	Optional<EventsRegistrationEntity> findByVendorId(String vendorId);

	List<EventsRegistrationEntity> findAll();

	List<EventsRegistrationEntity> search(String search);

	Long countAll();
}