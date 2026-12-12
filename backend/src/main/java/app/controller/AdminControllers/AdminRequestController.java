
package app.controller.AdminControllers;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import app.dto.RequestDto;
import app.service.AdminRequestService;

@RestController
@RequestMapping("/api/request")
public class AdminRequestController {

    private final AdminRequestService adminRequestService;

    public AdminRequestController(
            AdminRequestService adminRequestService) {
        this.adminRequestService = adminRequestService;
    }

    @GetMapping("/list")
    public ResponseEntity<List<RequestDto>> getAdminRequests(
            @RequestParam String type) {

        if (!"admin".equalsIgnoreCase(type)) {
            return ResponseEntity.badRequest().build();
        }

        List<RequestDto> requests =
                adminRequestService.getAdminRequests();

        return ResponseEntity.ok(requests);
    }
}
