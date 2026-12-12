package app.controller.AdminControllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import app.dto.AdminBookingReportsDto;
import app.service.AdminBookingReportsService;

@RestController
@RequestMapping("/api/admin/booking-reports")
public class AdminBookingReportsController {

    private final AdminBookingReportsService adminBookingReportsService;

    public AdminBookingReportsController(
            AdminBookingReportsService adminBookingReportsService) {

        this.adminBookingReportsService = adminBookingReportsService;
    }

    @GetMapping
    public ResponseEntity<List<AdminBookingReportsDto>> getAllBookingReports() {

        List<AdminBookingReportsDto> reports =
                adminBookingReportsService.getAllBookingReports();

        return new ResponseEntity<>(reports, HttpStatus.OK);
    }
}