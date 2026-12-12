
package app.controller.AdminControllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

import app.dto.CancellationRejectionRequest;
import app.dto.PaymentRefundRequest;
import app.dto.PaymentRefundResponse;
import app.entity.BookingCancellation;
import app.service.UserPaymentService;
import app.service.impl.AdminRefundServiceImpl;

@RestController
@RequestMapping("/api/admin")
public class AdminRefundController {

    @Autowired
    private AdminRefundServiceImpl adminRefundService;

    // 1. Initiate Refund
    @PostMapping("/payment/refund")
    public ResponseEntity<PaymentRefundResponse> initiateRefund(
            @RequestBody PaymentRefundRequest request,
            @RequestParam String adminId) {

        PaymentRefundResponse response =
                adminRefundService.initiateRefund(request, adminId);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // 2. Get Refund Details
    @GetMapping("/refund/{refundId}")
    public ResponseEntity<PaymentRefundResponse> getRefundById(
            @PathVariable String refundId) {

        PaymentRefundResponse response =
                adminRefundService.getRefundById(refundId);

        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/cancellations")
    public ResponseEntity<?> getAllCancellations(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String userId) {

        return ResponseEntity.ok(
                adminRefundService.getAllCancellationRequests(
                        status, userId));
    }
    
    @GetMapping("/{cancellationId}")
    public ResponseEntity<BookingCancellation> getCancellationById(
            @PathVariable String cancellationId) {

        return ResponseEntity.ok(
                adminRefundService.getCancellationById(cancellationId));
    }
    
    @PutMapping("/{cancellationId}/approve")
    public ResponseEntity<String> approveCancellation(
            @PathVariable String cancellationId,
            @RequestParam String adminId) {

        adminRefundService.approveCancellation(
                cancellationId, adminId);

        return ResponseEntity.ok(
                "Cancellation approved and refund processing initiated");
    }
    
    @PutMapping("/{cancellationId}/reject")
    public ResponseEntity<String> rejectCancellation(
            @PathVariable String cancellationId,
            @RequestParam String adminId,
            @RequestBody CancellationRejectionRequest request) {

        adminRefundService.rejectCancellation(
                cancellationId,
                adminId,
                request.getRejectionReason());

        return ResponseEntity.ok(
                "Cancellation request rejected successfully");
    }
}


