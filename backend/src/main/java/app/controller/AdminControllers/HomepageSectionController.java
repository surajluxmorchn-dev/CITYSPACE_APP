package app.controller.AdminControllers;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import app.dto.HomepageSectionRequest;
import app.dto.HomepageSectionResponse;
import app.service.HomepageSectionService;

@RestController
@RequestMapping("/api/admin/homepage/sections")
public class HomepageSectionController {

	private final HomepageSectionService service;

	public HomepageSectionController(HomepageSectionService service) {
		this.service = service;
	}

	// Get all homepage sections
	@GetMapping
	public List<HomepageSectionResponse> getAllSections() {
		return service.getAllSections();
	}

	// Get section by ID
	@GetMapping("/{id}")
	public HomepageSectionResponse getSectionById(@PathVariable Long id) {
		return service.getSectionById(id);
	}

	// Create a new section
	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public HomepageSectionResponse createSection(@RequestBody HomepageSectionRequest request) {
		return service.createSection(request);
	}

	// Update section details
	@PutMapping("/{id}")
	public HomepageSectionResponse updateSection(@PathVariable Long id, @RequestBody HomepageSectionRequest request) {
		return service.updateSection(id, request);
	}

	// Enable or disable a section
	@PatchMapping("/{id}/status")
	public HomepageSectionResponse updateStatus(@PathVariable Long id, @RequestParam Boolean enabled) {
		return service.updateStatus(id, enabled);
	}

	// Change display order of sections
	@PutMapping("/reorder")
	public String reorderSections(@RequestBody Map<Long, Integer> sectionOrders) {
		service.reorderSections(sectionOrders);
		return "Homepage sections reordered successfully";
	}

	// Update section configuration
	@PutMapping("/{id}/configuration")
	public String updateConfiguration(@PathVariable Long id, @RequestBody Map<String, String> request) {

		String configuration = request.get("configuration");

		service.updateConfiguration(id, configuration);

		return "Section configuration updated successfully";
	}
}
