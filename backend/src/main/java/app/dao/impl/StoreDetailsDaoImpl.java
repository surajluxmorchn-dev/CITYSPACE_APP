
package app.dao.impl;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import app.dao.StoreDetailsDao;
import app.dto.StoreDetailsRequest;
import app.entity.Event;
import app.entity.StoreDetails;
import app.entity.VendorStoreDetails;
import app.repository.EventRepository;
import app.repository.StoreDetailsRepository;
import app.repository.VendorStoreDetailsRepository;

import org.springframework.stereotype.Repository;

@Repository
public class StoreDetailsDaoImpl implements StoreDetailsDao {

    private final VendorStoreDetailsRepository vendorStoreDetailsRepository;
    private final EventRepository eventRepository;
    private final StoreDetailsRepository storeDetailsRepository;

    public StoreDetailsDaoImpl(
            VendorStoreDetailsRepository vendorStoreDetailsRepository,
            EventRepository eventRepository,
            StoreDetailsRepository storeDetailsRepository) {
        this.vendorStoreDetailsRepository = vendorStoreDetailsRepository;
        this.eventRepository = eventRepository;
        this.storeDetailsRepository = storeDetailsRepository;
    }

    @Override
    public int updateStoreDetails(
            String vendorId,
            StoreDetailsRequest request) {

        Optional<VendorStoreDetails> existing =
                vendorStoreDetailsRepository.findByVendorId(vendorId);
        if (existing.isEmpty()) {
            return 0;
        }

        VendorStoreDetails store = existing.get();
        applyRequest(store, request);
        vendorStoreDetailsRepository.save(store);
        return 1;
    }

    @Override
    public void upsertPublicStoreListing(
            String vendorId,
            StoreDetailsRequest request) {

        String normalizedVendorId = vendorId.trim();
        String storeId = "STORE_" + normalizedVendorId;
        String category = firstNonBlank(
                request.storeCategory(),
                request.mainCategory(),
                "Stores");
        String location = firstNonBlank(
                request.city(),
                request.area(),
                request.streetAddress());
        LocalDateTime now = LocalDateTime.now();

        Event event = eventRepository.findById(storeId).orElseGet(Event::new);
        event.setId(storeId);
        event.setVendorId(normalizedVendorId);
        event.setEventName(request.storeName());
        event.setEventStatus("ACTIVE");
        event.setEventLocation(location);
        event.setLatitude(toDouble(request.latitude()));
        event.setLongitude(toDouble(request.longitude()));
        event.setCategoryName("Stores");
        if (request.storeLogo() != null) {
            event.setEventImages(request.storeLogo().isBlank()
                    ? List.of()
                    : List.of(request.storeLogo()));
        } else if (event.getEventImages() == null) {
            event.setEventImages(List.of());
        }
        if (event.getCreatedAt() == null) {
            event.setCreatedAt(now);
            event.setCreatedBy(normalizedVendorId);
        }
        event.setUpdatedAt(now);
        event.setUpdatedBy(normalizedVendorId);
        eventRepository.save(event);

        StoreDetails details = storeDetailsRepository.findById(storeId)
                .orElseGet(StoreDetails::new);
        details.setStoreId(storeId);
        details.setVendorId(normalizedVendorId);
        details.setStoreName(request.storeName());
        if (request.storeLogo() != null || details.getStoreLogo() == null) {
            details.setStoreLogo(request.storeLogo());
        }
        details.setStoreDescription(request.storeDescription());
        details.setShortDescription(request.businessType());
        details.setAboutStore(request.storeDescription());
        details.setStoreLocation(location);
        details.setStoreCategory(category);
        details.setMainCategory(firstNonBlank(request.mainCategory(), category));
        details.setStreetAddress(request.streetAddress());
        details.setAddressType(request.addressType());
        details.setCity(request.city());
        details.setArea(request.area());
        details.setState(request.state());
        details.setPostalCode(request.postalCode());
        details.setLatitude(request.latitude());
        details.setLongitude(request.longitude());
        details.setStatus("ACTIVE");
        if (details.getCreatedAt() == null) {
            details.setCreatedAt(now);
            details.setCreatedBy(normalizedVendorId);
        }
        if (details.getRating() == null) {
            details.setRating(BigDecimal.ZERO);
        }
        if (details.getReviewCount() == null) {
            details.setReviewCount(0);
        }
        if (details.getSubcategories() == null || details.getSubcategories().isBlank()) {
            details.setSubcategories("[]");
        }
        details.setUpdatedAt(now);
        details.setUpdatedBy(normalizedVendorId);
        storeDetailsRepository.save(details);
    }

    private void applyRequest(
            VendorStoreDetails store,
            StoreDetailsRequest request) {
        store.setStoreName(request.storeName());
        store.setBusinessType(request.businessType());
        store.setStoreDescription(request.storeDescription());
        store.setStoreCategory(request.storeCategory());
        store.setMainCategory(request.mainCategory());
        store.setSubcategories(request.subcategories());
        store.setOrderProcessingTime(request.orderProcessingTime());
        store.setReturnPolicy(request.returnPolicy());
        store.setCancellationPolicy(request.cancellationPolicy());
        store.setGiftWrapping(request.giftWrapping());
        store.setStreetAddress(request.streetAddress());
        store.setAddressType(request.addressType());
        store.setCity(request.city());
        store.setArea(request.area());
        store.setState(request.state());
        store.setPostalCode(request.postalCode());
        store.setLatitude(request.latitude());
        store.setLongitude(request.longitude());
        store.setWorkingDaysHours(request.workingDaysHours());
        if (request.storeLogo() != null) {
            store.setStoreLogo(request.storeLogo());
        }
    }

    private Double toDouble(BigDecimal value) {
        return value == null ? null : value.doubleValue();
    }

    private String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value.trim();
            }
        }
        return "";
    }
}
