package app.dto;

import java.util.List;
import lombok.Data;

@Data
public class AdminCancelledBookingPageResponse {

    private List<AdminCancelledBookingRowResponse> items;
    private AdminCancelledBookingSummaryResponse summary;
    private int page;
    private int size;
    private long totalElements;
    private long totalPages;
    public void setTotalPages(long totalPages) {
        this.totalPages = totalPages;
    }
}
