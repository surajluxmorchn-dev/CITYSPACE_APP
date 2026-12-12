package app.dto;

import java.util.List;

import lombok.Data;

@Data
public class AdminBookingPageResponse {

    private List<AdminBookingRowResponse> items;
    private AdminBookingSummaryResponse summary;
    private int page;
    private int size;
    private long totalElements;
    private long totalPages;
    public void setTotalPages(long totalPages) {
        this.totalPages = totalPages;
    }
}
