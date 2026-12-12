package app.controller.AdminControllers;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import app.dto.AdminRevenueDto;
import app.service.AdminRevenueService;

@RestController
@RequestMapping("/api/admin/revenue")
public class AdminRevenueController {

    private final AdminRevenueService adminRevenueService;

    public AdminRevenueController(
            AdminRevenueService adminRevenueService) {

        this.adminRevenueService = adminRevenueService;
    }

    @GetMapping("/summary")
    public ResponseEntity<List<AdminRevenueDto>> getRevenueSummary() {

        List<AdminRevenueDto> response =
                adminRevenueService.getRevenueSummary();

        return ResponseEntity.ok(response);
    }
}