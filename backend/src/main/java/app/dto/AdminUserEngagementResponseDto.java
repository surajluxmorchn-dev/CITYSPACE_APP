
package app.dto;

import java.util.List;

public class AdminUserEngagementResponseDto {

    private List<AdminUserReportDto> userEngagementSummary;

    private List<AdminUserActivityDto> userActivities;

    public List<AdminUserReportDto> getUserEngagementSummary() {
        return userEngagementSummary;
    }

    public void setUserEngagementSummary(
            List<AdminUserReportDto> userEngagementSummary) {

        this.userEngagementSummary = userEngagementSummary;
    }

    public List<AdminUserActivityDto> getUserActivities() {
        return userActivities;
    }

    public void setUserActivities(
            List<AdminUserActivityDto> userActivities) {

        this.userActivities = userActivities;
    }
}
