package app.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import app.entity.VendorStoreDetails;

public interface VendorStoreDetailsRepository
        extends JpaRepository<VendorStoreDetails, Long> {

    Optional<VendorStoreDetails> findByVendorId(String vendorId);
}
