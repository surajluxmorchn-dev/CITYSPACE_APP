
package app.controller.AdminControllers;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import app.dto.VendorResponse;
import app.service.TotalVendorsService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/total-vendors")
@RequiredArgsConstructor
public class TotalVendorsController {

    private final TotalVendorsService totalVendorsService;

    // Total Vendors Count
    @GetMapping("/count")
    public ResponseEntity<Integer> getTotalVendors() {
        return ResponseEntity.ok(
                totalVendorsService.getTotalVendors());
    }

    // New Vendors - 7, 30, 90 Days
    @GetMapping("/new")
    public ResponseEntity<Integer> getNewVendors(
            @RequestParam(defaultValue = "30") int days) {

        return ResponseEntity.ok(
                totalVendorsService.getNewVendors(days));
    }

    // Active Vendors
    @GetMapping("/active")
    public ResponseEntity<Integer> getActiveVendors() {
        return ResponseEntity.ok(
                totalVendorsService.getActiveVendors());
    }

    // Pending Approvals
    @GetMapping("/pending")
    public ResponseEntity<Integer> getPendingApprovals() {
        return ResponseEntity.ok(
                totalVendorsService.getPendingApprovals());
    }

    // Vendors by Category
    @GetMapping("/by-category")
    public ResponseEntity<List<Map<String, Object>>> getVendorsByCategory() {
        return ResponseEntity.ok(
                totalVendorsService.getVendorsByCategory());
    }

    // Vendors by City
    @GetMapping("/by-city")
    public ResponseEntity<List<Map<String, Object>>> getVendorsByCity() {
        return ResponseEntity.ok(
                totalVendorsService.getVendorsByCity());
    }

    // Vendors by Status
    @GetMapping("/by-status")
    public ResponseEntity<List<Map<String, Object>>> getVendorsByStatus() {
        return ResponseEntity.ok(
                totalVendorsService.getVendorsByStatus());
    }

    // All Vendors
    @GetMapping
    public ResponseEntity<List<VendorResponse>> getAllVendors() {
        return ResponseEntity.ok(
                totalVendorsService.getAllVendors());
    }
}
