package app.controller.VendorControllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import app.dto.ApiResponseDto;
import app.dto.ActivitiesSettingsResponse;
import app.service.ActivitiesSettingsService;

@RestController
@RequestMapping("/api/activities/settings")
public class ActivitiesSettingsController {

    private final ActivitiesSettingsService activitiesSettingsService;

    public ActivitiesSettingsController(
            ActivitiesSettingsService activitiesSettingsService) {

        this.activitiesSettingsService = activitiesSettingsService;
    }

    // GET ACTIVITIES SETTINGS

    @GetMapping("/{vendorCategoryId}")
    public ResponseEntity<ApiResponseDto<ActivitiesSettingsResponse>>
            getActivitiesSettings(
                    @PathVariable Long vendorCategoryId) {

        // Validate vendor category ID
        if (vendorCategoryId == null || vendorCategoryId <= 0) {

            return ResponseEntity.badRequest().body(
                    ApiResponseDto.failure(
                            400,
                            "Invalid vendor category ID"
                    )
            );
        }

        // Retrieve activities settings
        ActivitiesSettingsResponse response =
                activitiesSettingsService.getActivitiesSettings(
                        vendorCategoryId
                );

        // Check whether settings exist
        if (response == null) {

            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                    ApiResponseDto.failure(
                            404,
                            "Activities settings not found"
                    )
            );
        }

        // Return success response
        return ResponseEntity.ok(
                ApiResponseDto.success(
                        200,
                        "Activities settings retrieved successfully",
                        response
                )
        );
    }
}