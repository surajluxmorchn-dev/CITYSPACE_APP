package app.service.impl;

import java.time.LocalDateTime;
import java.util.Locale;
import java.util.List;
import java.util.function.Function;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import app.dao.VendorRegistrationDao;
import app.dto.VendorRegistrationDto;
import app.entity.ActivityRegistration;
import app.entity.DiningRegistration;
import app.entity.EventsRegistrationEntity;
import app.entity.PlayVenueRegistration;
import app.entity.StoreRegistration;
import app.entity.Vendor;
import app.exception.GlobalException.InvalidVendorRegistrationException;
import app.exception.GlobalException.VendorRegistrationConflictException;
import app.exception.GlobalException.VendorRegistrationNotFoundException;
import app.mapper.ApplicationMapper;
import app.service.VendorRegistrationService;

@Service
public class VendorRegistrationServiceImpl implements VendorRegistrationService {

    private final VendorRegistrationDao registrationDao;
    private final ApplicationMapper mapper;

    public VendorRegistrationServiceImpl(
            VendorRegistrationDao registrationDao,
            ApplicationMapper mapper) {
        this.registrationDao = registrationDao;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public VendorRegistrationDto<Vendor> createVendor(Vendor vendor) {
        require(vendor, "Vendor");
        String vendorId = normalizeDocumentVendorId(vendor.getVendorId());
        vendor.setVendorId(vendorId);
        if (vendor.getStatus() == null || vendor.getStatus().isBlank()) {
            vendor.setStatus("ACTIVE");
        }
        rejectDuplicate(registrationDao.existsVendor(vendorId), "Vendor", vendorId);
        return mapper.toDto(registrationDao.saveVendor(vendor));
    }

    @Override
    public VendorRegistrationDto<Vendor> getVendor(String vendorId) {
        String normalizedVendorId = normalizeDocumentVendorId(vendorId);
        return registrationDao.findVendor(normalizedVendorId)
                .map(mapper::toDto)
                .orElseThrow(() -> notFound("Vendor", vendorId));
    }

    @Override
    public List<VendorRegistrationDto<Vendor>> searchVendors(String search) {
        return map(registrationDao.findVendors(normalizeSearch(search)), mapper::toDto);
    }

    @Override
    @Transactional
    public VendorRegistrationDto<StoreRegistration> createStore(
            StoreRegistration registration) {
        require(registration, "Store registration");
        String vendorId = requireId(registration.getVendorId(), "vendorId");
        registration.setVendorId(vendorId);
        rejectDuplicate(registrationDao.existsStore(vendorId),
                "Store registration", vendorId);
        setCreatedAtIfMissing(registration.getCreatedAt(), registration::setCreatedAt);
        return mapper.toDto(registrationDao.saveStore(registration));
    }

    @Override
    public VendorRegistrationDto<StoreRegistration> getStore(String vendorId) {
        return registrationDao.findStore(requireId(vendorId, "vendorId"))
                .map(mapper::toDto)
                .orElseThrow(() -> notFound("Store registration", vendorId));
    }

    @Override
    public List<VendorRegistrationDto<StoreRegistration>> searchStores(
            String search) {
        return map(registrationDao.findStores(normalizeSearch(search)), mapper::toDto);
    }

    @Override
    @Transactional
    public VendorRegistrationDto<PlayVenueRegistration> createPlayVenue(
            PlayVenueRegistration registration) {
        require(registration, "Play venue registration");
        String id = requireId(registration.getId(), "id");
        registration.setId(id);
        registration.setVendorId(requireId(registration.getVendorId(), "vendorId"));
        rejectDuplicate(registrationDao.existsPlayVenue(id),
                "Play venue registration", id);
        setCreatedAtIfMissing(registration.getCreatedAt(), registration::setCreatedAt);
        return mapper.toDto(registrationDao.savePlayVenue(registration));
    }

    @Override
    public VendorRegistrationDto<PlayVenueRegistration> getPlayVenue(String id) {
        return registrationDao.findPlayVenue(requireId(id, "id"))
                .map(mapper::toDto)
                .orElseThrow(() -> notFound("Play venue registration", id));
    }

    @Override
    public List<VendorRegistrationDto<PlayVenueRegistration>>
            getPlayVenuesByVendor(String vendorId) {
        return map(registrationDao.findPlayVenuesByVendor(
                requireId(vendorId, "vendorId")), mapper::toDto);
    }

    @Override
    public List<VendorRegistrationDto<PlayVenueRegistration>> searchPlayVenues(
            String search) {
        return map(registrationDao.findPlayVenues(normalizeSearch(search)), mapper::toDto);
    }

    @Override
    @Transactional
    public VendorRegistrationDto<ActivityRegistration> createActivity(
            ActivityRegistration registration) {
        require(registration, "Activity registration");
        String id = requireId(registration.getId(), "id");
        registration.setId(id);
        registration.setVendorId(requireId(registration.getVendorId(), "vendorId"));
        rejectDuplicate(registrationDao.existsActivity(id),
                "Activity registration", id);
        setCreatedAtIfMissing(registration.getCreatedAt(), registration::setCreatedAt);
        return mapper.toDto(registrationDao.saveActivity(registration));
    }

    @Override
    public VendorRegistrationDto<ActivityRegistration> getActivity(String id) {
        return registrationDao.findActivity(requireId(id, "id"))
                .map(mapper::toDto)
                .orElseThrow(() -> notFound("Activity registration", id));
    }

    @Override
    public List<VendorRegistrationDto<ActivityRegistration>>
            getActivitiesByVendor(String vendorId) {
        return map(registrationDao.findActivitiesByVendor(
                requireId(vendorId, "vendorId")), mapper::toDto);
    }

    @Override
    public List<VendorRegistrationDto<ActivityRegistration>> searchActivities(
            String search) {
        return map(registrationDao.findActivities(normalizeSearch(search)), mapper::toDto);
    }

    @Override
    @Transactional
    public VendorRegistrationDto<DiningRegistration> createDining(
            DiningRegistration registration) {
        require(registration, "Dining registration");
        String vendorId = requireId(registration.getVendorId(), "vendorId");
        registration.setVendorId(vendorId);
        rejectDuplicate(registrationDao.existsDining(vendorId),
                "Dining registration", vendorId);
        setCreatedAtIfMissing(registration.getCreatedAt(), registration::setCreatedAt);
        registration.beforeInsert();
        return mapper.toDto(registrationDao.saveDining(registration));
    }

    @Override
    public VendorRegistrationDto<DiningRegistration> getDining(String vendorId) {
        return registrationDao.findDining(requireId(vendorId, "vendorId"))
                .map(mapper::toDto)
                .orElseThrow(() -> notFound("Dining registration", vendorId));
    }

    @Override
    public List<VendorRegistrationDto<DiningRegistration>> searchDining(
            String search) {
        return map(registrationDao.findDiningRegistrations(normalizeSearch(search)),
                mapper::toDto);
    }

    @Override
    @Transactional
    public VendorRegistrationDto<EventsRegistrationEntity> createEvent(
            EventsRegistrationEntity registration) {
        require(registration, "Event registration");
        String vendorId = requireId(registration.getVendorId(), "vendorId");
        registration.setVendorId(vendorId);
        rejectDuplicate(registrationDao.existsEvent(vendorId),
                "Event registration", vendorId);
        setCreatedAtIfMissing(registration.getCreatedAt(), registration::setCreatedAt);
        registration.beforeInsert();
        return mapper.toDto(registrationDao.saveEvent(registration));
    }

    @Override
    public VendorRegistrationDto<EventsRegistrationEntity> getEvent(
            String vendorId) {
        return registrationDao.findEvent(requireId(vendorId, "vendorId"))
                .map(mapper::toDto)
                .orElseThrow(() -> notFound("Event registration", vendorId));
    }

    @Override
    public List<VendorRegistrationDto<EventsRegistrationEntity>> searchEvents(
            String search) {
        return map(registrationDao.findEventRegistrations(normalizeSearch(search)),
                mapper::toDto);
    }

    private <T, D> List<D> map(
            List<T> values,
            Function<T, D> mapperFunction) {
        return values.stream().map(mapperFunction).toList();
    }

    private void require(Object value, String label) {
        if (value == null) {
            throw new InvalidVendorRegistrationException(
                    label + " request body is required");
        }
    }

    private String requireId(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new InvalidVendorRegistrationException(
                    field + " is required");
        }
        return value.trim();
    }

    private String normalizeDocumentVendorId(String value) {
        String normalized = requireId(value, "vendorId")
                .toUpperCase(Locale.ROOT);
        if (normalized.startsWith("VND-")) {
            normalized = normalized.substring(4);
        }
        try {
            long numericId = Long.parseLong(normalized);
            if (numericId <= 0) {
                throw new NumberFormatException();
            }
            return Long.toString(numericId);
        } catch (NumberFormatException ex) {
            throw new InvalidVendorRegistrationException(
                    "Vendor ID must be a positive number, optionally prefixed with VND-");
        }
    }

    private String normalizeSearch(String search) {
        return search == null || search.isBlank() ? null : search.trim();
    }

    private void rejectDuplicate(boolean exists, String type, String id) {
        if (exists) {
            throw new VendorRegistrationConflictException(
                    type + " already exists for ID: " + id);
        }
    }

    private VendorRegistrationNotFoundException notFound(
            String type, String id) {
        return new VendorRegistrationNotFoundException(
                type + " not found for ID: " + id);
    }

    private void setCreatedAtIfMissing(
            LocalDateTime createdAt,
            java.util.function.Consumer<LocalDateTime> setter) {
        if (createdAt == null) {
            setter.accept(LocalDateTime.now());
        }
    }
}
