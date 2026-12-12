
package app.service.impl;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import app.dao.AdminUserReportDao;
import app.dto.AdminUserEngagementResponseDto;
import app.dto.AdminUserReportDto;
import app.service.AdminUserReportService;

@Service
public class AdminUserReportServiceImpl
        implements AdminUserReportService {

    private final AdminUserReportDao adminUserReportDao;

    public AdminUserReportServiceImpl(
            AdminUserReportDao adminUserReportDao) {

        this.adminUserReportDao = adminUserReportDao;
    }

    @Override
    public AdminUserEngagementResponseDto getUserReports() {

        LocalDateTime now = LocalDateTime.now();

        List<AdminUserReportDto> reports = new ArrayList<>();

        // =====================================
        // LAST 7 DAYS
        // =====================================

        LocalDateTime sevenDaysStart = now.minusDays(7);
        LocalDateTime sevenDaysComparisonStart = now.minusDays(14);

        reports.add(
                adminUserReportDao.getUserReport(
                        "Last 7 Days",
                        sevenDaysStart,
                        now,
                        sevenDaysComparisonStart
                )
        );

        // =====================================
        // LAST 30 DAYS
        // =====================================

        LocalDateTime thirtyDaysStart = now.minusDays(30);
        LocalDateTime thirtyDaysComparisonStart = now.minusDays(60);

        reports.add(
                adminUserReportDao.getUserReport(
                        "Last 30 Days",
                        thirtyDaysStart,
                        now,
                        thirtyDaysComparisonStart
                )
        );

        // =====================================
        // LAST QUARTER
        // Previous completed calendar quarter
        // =====================================

        YearMonth currentMonth = YearMonth.from(now);

        int quarterStartMonth =
                ((currentMonth.getMonthValue() - 1) / 3) * 3 + 1;

        LocalDateTime currentQuarterStart =
                LocalDateTime.of(
                        currentMonth.getYear(),
                        quarterStartMonth,
                        1,
                        0,
                        0
                );

        LocalDateTime previousQuarterStart =
                currentQuarterStart.minusMonths(3);

        LocalDateTime precedingQuarterStart =
                previousQuarterStart.minusMonths(3);

        reports.add(
                adminUserReportDao.getUserReport(
                        "Last Quarter",
                        previousQuarterStart,
                        currentQuarterStart,
                        precedingQuarterStart
                )
        );

        // =====================================
        // COMBINED RESPONSE
        // =====================================

        AdminUserEngagementResponseDto response =
                new AdminUserEngagementResponseDto();

        response.setUserEngagementSummary(reports);

        response.setUserActivities(
                adminUserReportDao.getUserActivities()
        );

        return response;
    }
}