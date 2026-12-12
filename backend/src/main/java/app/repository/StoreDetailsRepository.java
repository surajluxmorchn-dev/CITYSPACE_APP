package app.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import app.entity.StoreDetails;

public interface StoreDetailsRepository
        extends JpaRepository<StoreDetails, String> {

    Optional<StoreDetails> findByVendorId(String vendorId);
}
