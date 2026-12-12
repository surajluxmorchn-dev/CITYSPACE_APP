package app.controller.UserControllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import app.service.EventService;
import app.dto.ApiResponseDto;
import app.dto.CategoryResponse;
import app.dto.EventResponseDto;
import app.entity.Event;

@RestController
@RequestMapping("/api/events")
public class Eventcontroller {

    private final EventService eventService;

    public Eventcontroller(EventService eventService) {
        this.eventService = eventService;
    }

    // 1. GET ALL EVENTS

    @GetMapping
    public ResponseEntity<ApiResponseDto<List<Event>>> getAllEvents() {

        return ResponseEntity.ok(
                ApiResponseDto.success(
                        200,
                        "Events retrieved successfully",
                        eventService.getAllEvents()
                )
        );
    }

    // 2. GET EVENT CATEGORIES

    @GetMapping("/categories")
    public ResponseEntity<ApiResponseDto<List<CategoryResponse>>>
            getEventCategories(

                    @RequestParam(required = false) Double latitude,
                    @RequestParam(required = false) Double longitude,
                    @RequestParam(required = false) String location,
                    @RequestParam(defaultValue = "10") double radius) {

        List<CategoryResponse> response =
                eventService.getEventCategories(
                        latitude,
                        longitude,
                        radius,
                        location
                );

        return ResponseEntity.ok(
                ApiResponseDto.success(
                        200,
                        "Event categories retrieved successfully",
                        response
                )
        );
    }

    // 3. GET EVENT BY ID

    @GetMapping("/{eventId}")
    public ResponseEntity<ApiResponseDto<Event>> getEventById(
            @PathVariable String eventId) {

        Event event = eventService.getEventById(eventId);

        if (event == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(
                            ApiResponseDto.failure(
                                    404,
                                    "Event not found"
                            )
                    );
        }

        return ResponseEntity.ok(
                ApiResponseDto.success(
                        200,
                        "Event retrieved successfully",
                        event
                )
        );
    }

    // 4. GET EVENTS BY CATEGORY

    @GetMapping("/category/{categoryId}")
    public ResponseEntity<ApiResponseDto<List<Event>>> getByCategory(
            @PathVariable String categoryId) {

        return ResponseEntity.ok(
                ApiResponseDto.success(
                        200,
                        "Category events retrieved successfully",
                        eventService.getEventsByCategory(categoryId)
                )
        );
    }

    // 5. GET EVENTS BY SUBCATEGORY

    @GetMapping("/subcategory/{subcategoryId}")
    public ResponseEntity<ApiResponseDto<List<Event>>> getBySubcategory(
            @PathVariable String subcategoryId) {

        return ResponseEntity.ok(
                ApiResponseDto.success(
                        200,
                        "Subcategory events retrieved successfully",
                        eventService.getEventsBySubcategory(subcategoryId)
                )
        );
    }

    // 6. GET EVENTS BY LOCATION

    @GetMapping("/location/{location}")
    public ResponseEntity<ApiResponseDto<List<Event>>> getByLocation(
            @PathVariable String location) {

        return ResponseEntity.ok(
                ApiResponseDto.success(
                        200,
                        "Location events retrieved successfully",
                        eventService.getEventsByLocation(location)
                )
        );
    }

    // 7. SEARCH EVENTS BY NAME

    @GetMapping("/search")
    public ResponseEntity<ApiResponseDto<List<Event>>> search(
            @RequestParam String name) {

        return ResponseEntity.ok(
                ApiResponseDto.success(
                        200,
                        "Event search completed successfully",
                        eventService.searchEventsByName(name)
                )
        );
    }

    // 8. GET EVENTS BY DATE

    @GetMapping("/date")
    public ResponseEntity<ApiResponseDto<List<Event>>> getByDate(
            @RequestParam String from,
            @RequestParam String to) {

        return ResponseEntity.ok(
                ApiResponseDto.success(
                        200,
                        "Events retrieved successfully",
                        eventService.getEventsByDate(from, to)
                )
        );
    }

    // 9. GET EVENTS BY VENDOR

    @GetMapping("/vendor/{vendorId}")
    public ResponseEntity<ApiResponseDto<List<Event>>> getByVendor(
            @PathVariable String vendorId) {

        return ResponseEntity.ok(
                ApiResponseDto.success(
                        200,
                        "Vendor events retrieved successfully",
                        eventService.getEventsByVendor(vendorId)
                )
        );
    }

    // 10. GET EVENTS BY USER

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponseDto<List<Event>>> getByUser(
            @PathVariable String userId) {

        return ResponseEntity.ok(
                ApiResponseDto.success(
                        200,
                        "User events retrieved successfully",
                        eventService.getEventsByUser(userId)
                )
        );
    }

    // 11. GET NEARBY EVENTS

    @GetMapping("/nearby")
    public ResponseEntity<ApiResponseDto<List<Event>>> getNearby(
            @RequestParam double latitude,
            @RequestParam double longitude,
            @RequestParam(defaultValue = "10") double radiusKm) {

        List<Event> response =
                eventService.getNearbyEvents(
                        latitude,
                        longitude,
                        radiusKm
                );

        return ResponseEntity.ok(
                ApiResponseDto.success(
                        200,
                        "Nearby events retrieved successfully",
                        response
                )
        );
    }

    // 12. CREATE EVENT

    @PostMapping
    public ResponseEntity<ApiResponseDto<String>> create(
            @RequestBody Event event) {

        String response = eventService.createEvent(event);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(
                        ApiResponseDto.success(
                                201,
                                "Event created successfully",
                                response
                        )
                );
    }

    // 13. UPDATE EVENT

    @PutMapping("/{eventId}")
    public ResponseEntity<ApiResponseDto<String>> update(
            @PathVariable String eventId,
            @RequestBody Event event) {

        event.setId(eventId);

        String response = eventService.updateEvent(event);

        return ResponseEntity.ok(
                ApiResponseDto.success(
                        200,
                        "Event updated successfully",
                        response
                )
        );
    }

    // 14. UPDATE EVENT STATUS

    @PutMapping("/{eventId}/status")
    public ResponseEntity<ApiResponseDto<String>> updateStatus(
            @PathVariable String eventId,
            @RequestParam String status) {

        String response =
                eventService.updateEventStatus(
                        eventId,
                        status
                );

        return ResponseEntity.ok(
                ApiResponseDto.success(
                        200,
                        "Event status updated successfully",
                        response
                )
        );
    }

    // 15. UPDATE ARTIST DETAILS

    @PutMapping("/{eventId}/artist-details")
    public ResponseEntity<ApiResponseDto<String>> updateArtistDetails(
            @PathVariable String eventId,
            @RequestBody Event event) {

        String response =
                eventService.updateArtistDetails(
                        eventId,
                        event
                );

        return ResponseEntity.ok(
                ApiResponseDto.success(
                        200,
                        "Artist details updated successfully",
                        response
                )
        );
    }

    // 16. UPDATE TICKET MULTIPLIERS

    @PutMapping("/{eventId}/ticket-multipliers")
    public ResponseEntity<ApiResponseDto<String>>
            updateTicketMultipliers(

                    @PathVariable String eventId,
                    @RequestParam Double vipMultiplier,
                    @RequestParam Double premiumMultiplier) {

        String response =
                eventService.updateTicketMultipliers(
                        eventId,
                        vipMultiplier,
                        premiumMultiplier
                );

        return ResponseEntity.ok(
                ApiResponseDto.success(
                        200,
                        "Ticket multipliers updated successfully",
                        response
                )
        );
    }

    // 17. DELETE EVENT

    @DeleteMapping("/{eventId}")
    public ResponseEntity<ApiResponseDto<String>> deleteEvent(
            @PathVariable String eventId) {

        String response = eventService.deleteEvent(eventId);

        return ResponseEntity.ok(
                ApiResponseDto.success(
                        200,
                        "Event deleted successfully",
                        response
                )
        );
    }
}