package app.dao;

import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.List;

import app.util.VendorCategory;

public interface VendorPerformanceDashboardDao {

    record Daily(
            String vendorId,
            String vendorName,
            String businessName,
            VendorCategory category,
            LocalDate day,
            long bookings,
            long completed,
            long cancelled,
            long[] stars,
            BigDecimal earnings) {
    }

    List<Daily> findDaily(
            LocalDate start,
            LocalDate end,
            VendorCategory category,
            String search,
            String vendorId);
}