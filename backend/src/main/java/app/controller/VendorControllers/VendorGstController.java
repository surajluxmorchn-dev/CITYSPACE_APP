
package app.controller.VendorControllers;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import app.dto.VendorGstRequest;
import app.service.VendorGstService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/vendors/gst")

public class VendorGstController {

	private final VendorGstService vendorGstService;

	@PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<Map<String, String>> submitGst(@Valid @ModelAttribute VendorGstRequest request) {

		String message = vendorGstService.submitGst(request);

		return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("message", message));
	}
}