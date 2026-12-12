
package app.event;

import java.time.LocalDateTime;

import app.util.VendorCategory;

public record VendorStatusEmailEvent(

        String vendorId,

        VendorCategory category,

        String action,

        String reason,

        Long adminId,

        LocalDateTime startDate,

        LocalDateTime endDate

) {
}
