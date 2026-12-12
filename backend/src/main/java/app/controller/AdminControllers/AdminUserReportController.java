
package app.controller.AdminControllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import app.dto.AdminUserEngagementResponseDto;
import app.service.AdminUserReportService;

@RestController
@RequestMapping("/api/admin/user-report")
public class AdminUserReportController {

    private final AdminUserReportService adminUserReportService;

    public AdminUserReportController(
            AdminUserReportService adminUserReportService) {

        this.adminUserReportService = adminUserReportService;
    }

    @GetMapping
    public ResponseEntity<AdminUserEngagementResponseDto> getUserReports() {

        AdminUserEngagementResponseDto response =
                adminUserReportService.getUserReports();

        return new ResponseEntity<>(
                response,
                HttpStatus.OK
        );
    }
}
