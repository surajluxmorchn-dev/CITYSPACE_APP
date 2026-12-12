
package app.dto;

public class AdminUserReportDto {

    private String period;
    private Long activeUsers;
    private Long newUsers;
    private Long returningUsers;
    private Long retentionUsers;

    public String getPeriod() {
        return period;
    }

    public void setPeriod(String period) {
        this.period = period;
    }

    public Long getActiveUsers() {
        return activeUsers;
    }

    public void setActiveUsers(Long activeUsers) {
        this.activeUsers = activeUsers;
    }

    public Long getNewUsers() {
        return newUsers;
    }

    public void setNewUsers(Long newUsers) {
        this.newUsers = newUsers;
    }

    public Long getReturningUsers() {
        return returningUsers;
    }

    public void setReturningUsers(Long returningUsers) {
        this.returningUsers = returningUsers;
    }

    public Long getRetentionUsers() {
        return retentionUsers;
    }

    public void setRetentionUsers(Long retentionUsers) {
        this.retentionUsers = retentionUsers;
    }
}
