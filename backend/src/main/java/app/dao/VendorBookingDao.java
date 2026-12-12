package app.dao;

import java.util.List;
import java.util.Optional;

import app.entity.VendorBooking;

public interface VendorBookingDao {

	VendorBooking save(VendorBooking booking);

	Optional<VendorBooking> findById(Long bookingId);

	List<VendorBooking> findByVendorId(String vendorId);

	Long countBookings(String vendorId);

	Long countCompletedBookings(String vendorId);

	Long countCancelledBookings(String vendorId);
}