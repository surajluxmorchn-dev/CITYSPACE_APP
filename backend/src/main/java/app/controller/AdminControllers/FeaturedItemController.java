
package app.controller.AdminControllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import app.dto.FeaturedItemRequest;
import app.dto.FeaturedItemResponse;
import app.dto.FeaturedItemSettingsRequest;
import app.dto.FeaturedItemCampaignRequest;
import app.entity.FeaturedItemSettings;
import app.entity.FeaturedItemCampaign;
import app.service.FeaturedItemService;
import app.service.FeaturedItemSettingsService;
import app.service.FeaturedItemCampaignService;

@RestController
@RequestMapping("/api/admin/content/featured-items")
@CrossOrigin(origins = "http://localhost:5173")
public class FeaturedItemController {

    private final FeaturedItemService featuredItemService;
    private final FeaturedItemSettingsService settingsService;
    private final FeaturedItemCampaignService campaignService;

    public FeaturedItemController(
            FeaturedItemService featuredItemService,
            FeaturedItemSettingsService settingsService,
            FeaturedItemCampaignService campaignService) {

        this.featuredItemService = featuredItemService;
        this.settingsService = settingsService;
        this.campaignService = campaignService;
    }

    // Get all featured items
    @GetMapping
    public ResponseEntity<List<FeaturedItemResponse>> getAllFeaturedItems(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String regionId,
            @RequestParam(required = false) String search) {

        return ResponseEntity.ok(
                featuredItemService.getAllFeaturedItems(
                        category, regionId, search));
    }

    // Get featured item by ID
    @GetMapping("/{id}")
    public ResponseEntity<FeaturedItemResponse> getFeaturedItemById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                featuredItemService.getFeaturedItemById(id));
    }

    // Add featured item
    @PostMapping
    public ResponseEntity<FeaturedItemResponse> addFeaturedItem(
            @RequestBody FeaturedItemRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(featuredItemService.addFeaturedItem(request));
    }

    // Update featured item
    @PatchMapping("/{id}")
    public ResponseEntity<FeaturedItemResponse> updateFeaturedItem(
            @PathVariable Long id,
            @RequestBody FeaturedItemRequest request) {

        return ResponseEntity.ok(
                featuredItemService.updateFeaturedItem(id, request));
    }

    // Delete featured item
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteFeaturedItem(
            @PathVariable Long id) {

        featuredItemService.deleteFeaturedItem(id);

        return ResponseEntity.ok("Featured item deleted successfully");
    }

    // Save or update settings
    @PutMapping("/settings")
    public ResponseEntity<FeaturedItemSettings> saveSettings(
            @RequestBody FeaturedItemSettingsRequest request) {

        return ResponseEntity.ok(
                settingsService.saveOrUpdateSettings(request));
    }

    // Create campaign for featured item
    @PostMapping("/{id}/campaign")
    public ResponseEntity<FeaturedItemCampaign> createCampaign(
            @PathVariable Long id,
            @RequestBody FeaturedItemCampaignRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(campaignService.createCampaign(id, request));
    }

    // Get campaign by campaign ID
    @GetMapping("/campaign/{campaignId}")
    public ResponseEntity<FeaturedItemCampaign> getCampaign(
            @PathVariable Long campaignId) {

        return ResponseEntity.ok(
                campaignService.getCampaign(campaignId));
    }

    // Update campaign
    @PutMapping("/campaign/{campaignId}")
    public ResponseEntity<FeaturedItemCampaign> updateCampaign(
            @PathVariable Long campaignId,
            @RequestBody FeaturedItemCampaignRequest request) {

        return ResponseEntity.ok(
                campaignService.updateCampaign(campaignId, request));
    }
}
