
package app.event;

import java.util.Comparator;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import app.dto.VendorActionHistoryDto;
import app.dto.VendorEmailDto;
import app.dto.VendorInfoDto;
import app.service.VendorEmailService;
import app.service.VendorManagementService;
import app.util.VendorActionType;

@Component
public class VendorStatusEmailListener {

    private static final Logger log =
            LoggerFactory.getLogger(
                    VendorStatusEmailListener.class);

    private final VendorEmailService emailService;

    private final VendorManagementService vendorService;

    // ==========================================
    // CONSTRUCTOR INJECTION
    // ==========================================

    public VendorStatusEmailListener(
            VendorEmailService emailService,
            VendorManagementService vendorService) {

        this.emailService = emailService;
        this.vendorService = vendorService;
    }

    // ==========================================
    // AUTOMATIC EMAIL AFTER TRANSACTION COMMIT
    // ==========================================

    @TransactionalEventListener(
            phase = TransactionPhase.AFTER_COMMIT)
    public void onVendorStatusChanged(
            VendorStatusEmailEvent event) {

        try {

            if (event == null) {
                log.warn("Vendor email event is null");
                return;
            }

            // ==================================
            // 1. GET VENDOR INFORMATION
            // ==================================

            VendorInfoDto vendor =
                    vendorService.getVendorById(
                            event.vendorId(),
                            event.category());

            if (vendor == null) {

                log.error(
                        "Vendor not found: {}",
                        event.vendorId());

                return;
            }

            // ==================================
            // 2. GET REGISTERED EMAIL
            // ==================================

            String recipient =
                    vendor.getEmail();

            if (recipient == null
                    || recipient.isBlank()) {

                log.error(
                        "Registered email missing for vendor: {}",
                        event.vendorId());

                return;
            }

            // ==================================
            // 3. PREPARE EMAIL DTO
            // ==================================

            VendorEmailDto dto =
                    new VendorEmailDto();

            dto.setVendorId(
                    vendor.getVendorId());

            dto.setVendorName(
                    vendor.getVendorName());

            dto.setVendorEmail(recipient);

            // ==================================
            // 4. AUTOMATIC BLOCK EMAIL
            // ==================================

            if ("BLOCKED".equalsIgnoreCase(
                    event.action())) {

                dto.setBlockReason(
                        event.reason());

                dto.setBlockStartDate(
                        event.startDate());

                dto.setBlockEndDate(
                        event.endDate());

                emailService.sendBlockEmail(dto);

                log.info(
                        "Block email sent successfully. "
                        + "Vendor ID: {}, Email: {}",
                        event.vendorId(),
                        recipient);

                return;
            }

            // ==================================
            // 5. AUTOMATIC UNBLOCK EMAIL
            // ==================================

            if ("UNBLOCKED".equalsIgnoreCase(
                    event.action())) {

                List<VendorActionHistoryDto> history =
                        vendorService.getVendorHistory(
                                event.vendorId());

                // Find the most recent block action
                // preceding this unblock event.

                VendorActionHistoryDto previousBlock =
                        history.stream()

                        .filter(h ->
                                h.getCategory()
                                        == event.category())

                        .filter(h ->
                                h.getActionType()
                                        == VendorActionType.BLOCKED)

                        .filter(h ->
                                h.getActionDate() != null)

                        .filter(h ->
                                !h.getActionDate()
                                        .isAfter(event.startDate()))

                        .max(
                                Comparator.comparing(
                                        VendorActionHistoryDto
                                                ::getActionDate))

                        .orElse(null);

                if (previousBlock == null) {

                    log.error(
                            "Previous block history not found "
                            + "for vendor: {}",
                            event.vendorId());

                    return;
                }

                if (previousBlock.getBlockStartDate()
                        == null) {

                    log.error(
                            "Previous block start date missing "
                            + "for vendor: {}",
                            event.vendorId());

                    return;
                }

                // Previous block details

                dto.setBlockStartDate(
                        previousBlock.getBlockStartDate());

                dto.setBlockEndDate(
                        previousBlock.getBlockEndDate());

                dto.setBlockReason(
                        previousBlock.getReason() == null
                                ? "Not specified"
                                : previousBlock
                                        .getReason()
                                        .name());

                // Current unblock date

                dto.setUnblockedDate(
                        event.startDate());

                // Send reactivation email

                emailService.sendUnblockEmail(dto);

                log.info(
                        "Unblock email sent successfully. "
                        + "Vendor ID: {}, Email: {}",
                        event.vendorId(),
                        recipient);

                return;
            }

            // ==================================
            // 6. UNKNOWN ACTION
            // ==================================

            log.warn(
                    "Unsupported vendor email action: {}",
                    event.action());

        } catch (Exception ex) {

            // Do not throw an exception here.
            // The block/unblock transaction has
            // already committed successfully.

            log.error(
                    "Automatic email failed for vendor: {}",
                    event == null
                            ? "UNKNOWN"
                            : event.vendorId(),
                    ex);
        }
    }
}
