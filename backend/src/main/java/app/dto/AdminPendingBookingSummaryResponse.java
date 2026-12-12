package app.dto;

import lombok.Data;

@Data
public class AdminPendingBookingSummaryResponse {

    private long pending;
    private long confirmed;
    private long cancelled;
    private long completed;
    private long total;
}