package app.dto;

import java.time.LocalDate;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class VendorPerformanceDashboardDto {

    private String selectedPeriod;

    private LocalDate startDate;

    private LocalDate endDate;

    private VendorPerformanceSummaryDto summary;

    private List<VendorPerformanceDto> leaderboard;

    private List<VendorPerformanceTrendDto> trends;

    private List<VendorRatingBreakdownDto> ratingBreakdown;
}