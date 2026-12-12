package app.dao;

import java.util.List;
import java.util.Optional;

import app.entity.DiningRegistration;

public interface DiningRegistrationDao {

	Optional<DiningRegistration> findByVendorId(String vendorId);

	List<DiningRegistration> findAll();

	List<DiningRegistration> search(String search);

	Long countAll();
}