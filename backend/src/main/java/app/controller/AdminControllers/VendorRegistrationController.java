package app.controller.AdminControllers;

import java.util.List;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import app.dto.ApiResponseDto;
import app.dto.VendorRegistrationDto;
import app.entity.ActivityRegistration;
import app.entity.DiningRegistration;
import app.entity.EventsRegistrationEntity;
import app.entity.PlayVenueRegistration;
import app.entity.StoreRegistration;
import app.entity.Vendor;
import app.service.VendorRegistrationService;

@RestController
@RequestMapping("/api/admin/vendor-registrations")
public class VendorRegistrationController {

    private final VendorRegistrationService service;

    public VendorRegistrationController(VendorRegistrationService service) {
        this.service = service;
    }

    @PostMapping("/vendors")
    public ResponseEntity<ApiResponseDto<VendorRegistrationDto<Vendor>>> createVendor(
            @Valid @RequestBody Vendor request) {
        return created("Vendor registration created",
                service.createVendor(request));
    }

    @GetMapping("/vendors")
    public ResponseEntity<ApiResponseDto<List<VendorRegistrationDto<Vendor>>>> getVendors(
            @RequestParam(required = false) String search) {
        return ok("Vendor registrations retrieved",
                service.searchVendors(search));
    }

    @GetMapping("/vendors/{vendorId}")
    public ResponseEntity<ApiResponseDto<VendorRegistrationDto<Vendor>>> getVendor(
            @PathVariable String vendorId) {
        return ok("Vendor registration retrieved", service.getVendor(vendorId));
    }

    @PostMapping("/stores")
    public ResponseEntity<ApiResponseDto<VendorRegistrationDto<StoreRegistration>>> createStore(
            @Valid @RequestBody StoreRegistration request) {
        return created("Store registration created",
                service.createStore(request));
    }

    @GetMapping("/stores")
    public ResponseEntity<ApiResponseDto<List<VendorRegistrationDto<StoreRegistration>>>> getStores(
            @RequestParam(required = false) String search) {
        return ok("Store registrations retrieved", service.searchStores(search));
    }

    @GetMapping("/stores/{vendorId}")
    public ResponseEntity<ApiResponseDto<VendorRegistrationDto<StoreRegistration>>> getStore(
            @PathVariable String vendorId) {
        return ok("Store registration retrieved", service.getStore(vendorId));
    }

    @PostMapping("/play-venues")
    public ResponseEntity<ApiResponseDto<VendorRegistrationDto<PlayVenueRegistration>>> createPlayVenue(
            @Valid @RequestBody PlayVenueRegistration request) {
        return created("Play venue registration created",
                service.createPlayVenue(request));
    }

    @GetMapping("/play-venues")
    public ResponseEntity<ApiResponseDto<List<VendorRegistrationDto<PlayVenueRegistration>>>> getPlayVenues(
            @RequestParam(required = false) String search) {
        return ok("Play venue registrations retrieved",
                service.searchPlayVenues(search));
    }

    @GetMapping("/play-venues/{id}")
    public ResponseEntity<ApiResponseDto<VendorRegistrationDto<PlayVenueRegistration>>> getPlayVenue(
            @PathVariable String id) {
        return ok("Play venue registration retrieved",
                service.getPlayVenue(id));
    }

    @GetMapping("/vendors/{vendorId}/play-venues")
    public ResponseEntity<ApiResponseDto<List<VendorRegistrationDto<PlayVenueRegistration>>>>
            getPlayVenuesByVendor(@PathVariable String vendorId) {
        return ok("Vendor play venue registrations retrieved",
                service.getPlayVenuesByVendor(vendorId));
    }

    @PostMapping("/activities")
    public ResponseEntity<ApiResponseDto<VendorRegistrationDto<ActivityRegistration>>> createActivity(
            @Valid @RequestBody ActivityRegistration request) {
        return created("Activity registration created",
                service.createActivity(request));
    }

    @GetMapping("/activities")
    public ResponseEntity<ApiResponseDto<List<VendorRegistrationDto<ActivityRegistration>>>> getActivities(
            @RequestParam(required = false) String search) {
        return ok("Activity registrations retrieved",
                service.searchActivities(search));
    }

    @GetMapping("/activities/{id}")
    public ResponseEntity<ApiResponseDto<VendorRegistrationDto<ActivityRegistration>>> getActivity(
            @PathVariable String id) {
        return ok("Activity registration retrieved", service.getActivity(id));
    }

    @GetMapping("/vendors/{vendorId}/activities")
    public ResponseEntity<ApiResponseDto<List<VendorRegistrationDto<ActivityRegistration>>>>
            getActivitiesByVendor(@PathVariable String vendorId) {
        return ok("Vendor activity registrations retrieved",
                service.getActivitiesByVendor(vendorId));
    }

    @PostMapping("/dining")
    public ResponseEntity<ApiResponseDto<VendorRegistrationDto<DiningRegistration>>> createDining(
            @Valid @RequestBody DiningRegistration request) {
        return created("Dining registration created",
                service.createDining(request));
    }

    @GetMapping("/dining")
    public ResponseEntity<ApiResponseDto<List<VendorRegistrationDto<DiningRegistration>>>> getDining(
            @RequestParam(required = false) String search) {
        return ok("Dining registrations retrieved",
                service.searchDining(search));
    }

    @GetMapping("/dining/{vendorId}")
    public ResponseEntity<ApiResponseDto<VendorRegistrationDto<DiningRegistration>>> getDiningByVendor(
            @PathVariable String vendorId) {
        return ok("Dining registration retrieved",
                service.getDining(vendorId));
    }

    @PostMapping("/events")
    public ResponseEntity<ApiResponseDto<VendorRegistrationDto<EventsRegistrationEntity>>> createEvent(
            @Valid @RequestBody EventsRegistrationEntity request) {
        return created("Event registration created",
                service.createEvent(request));
    }

    @GetMapping("/events")
    public ResponseEntity<ApiResponseDto<List<VendorRegistrationDto<EventsRegistrationEntity>>>> getEvents(
            @RequestParam(required = false) String search) {
        return ok("Event registrations retrieved",
                service.searchEvents(search));
    }

    @GetMapping("/events/{vendorId}")
    public ResponseEntity<ApiResponseDto<VendorRegistrationDto<EventsRegistrationEntity>>> getEvent(
            @PathVariable String vendorId) {
        return ok("Event registration retrieved",
                service.getEvent(vendorId));
    }

    private <T> ResponseEntity<ApiResponseDto<T>> ok(String message, T data) {
        return ResponseEntity.ok(ApiResponseDto.success(message, data));
    }

    private <T> ResponseEntity<ApiResponseDto<T>> created(
            String message, T data) {
        return ResponseEntity.status(201)
                .body(ApiResponseDto.success(message, data));
    }
}
