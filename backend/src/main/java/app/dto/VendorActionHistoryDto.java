package app.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import app.util.BlockReason;
import app.util.VendorActionType;
import app.util.VendorCategory;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class VendorActionHistoryDto {

    // HISTORY INFORMATION

    private Long historyId;

    // VENDOR INFORMATION

    private String vendorId;
    private String vendorName;
    private String businessName;
    private VendorCategory category;

    // ADMIN INFORMATION

    private Long adminId;
    private String adminName;

    // ACTION INFORMATION

    private VendorActionType actionType;
    private BlockReason reason;
    private String internalNotes;
    private LocalDateTime actionDate;

    // BLOCK DURATION INFORMATION

    private LocalDateTime blockStartDate;
    private LocalDateTime blockEndDate;
    private boolean permanent;
    private Long blockDays;

    // RECORD INFORMATION

    private LocalDateTime createdAt;

    // MONTHLY REPORT INFORMATION

    private String month;
    private Integer year;

    // PAYOUT INFORMATION

    private BigDecimal payoutAmount;
}