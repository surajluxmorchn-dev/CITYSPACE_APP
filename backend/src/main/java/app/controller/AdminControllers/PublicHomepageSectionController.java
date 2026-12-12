
package app.controller.AdminControllers;

import app.dto.HomepageSectionResponse;
import app.service.HomepageSectionService;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/public/homepage/sections")
public class PublicHomepageSectionController {

	private final HomepageSectionService service;

	public PublicHomepageSectionController(HomepageSectionService service) {
		this.service = service;
	}

	// Get enabled homepage sections for APP or WEB
	@GetMapping
	public List<HomepageSectionResponse> getPublicSections(@RequestParam String platform) {

		return service.getPublicSections(platform.toUpperCase());
	}
}
