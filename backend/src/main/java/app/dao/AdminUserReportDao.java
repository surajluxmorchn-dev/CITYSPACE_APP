
package app.dao;

import java.time.LocalDateTime;
import java.util.List;

import app.dto.AdminUserActivityDto;
import app.dto.AdminUserReportDto;

public interface AdminUserReportDao {

    AdminUserReportDto getUserReport(
            String period,
            LocalDateTime startDate,
            LocalDateTime endDate,
            LocalDateTime comparisonStartDate
    );

    List<AdminUserActivityDto> getUserActivities();
}
