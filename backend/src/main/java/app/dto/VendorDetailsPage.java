package app.dto;

import java.util.List;

public class VendorDetailsPage {
    private List<VendorDetailRow> items = List.of();
    private int page;
    private int size;
    private long totalElements;
    private long totalPages;

    public List<VendorDetailRow> getItems() {
        return items;
    }

    public void setItems(List<VendorDetailRow> items) {
        this.items = items;
    }

    public int getPage() {
        return page;
    }

    public void setPage(int page) {
        this.page = page;
    }

    public int getSize() {
        return size;
    }

    public void setSize(int size) {
        this.size = size;
    }

    public long getTotalElements() {
        return totalElements;
    }

    public void setTotalElements(long totalElements) {
        this.totalElements = totalElements;
    }

    public long getTotalPages() {
        return totalPages;
    }

    public void setTotalPages(long totalPages) {
        this.totalPages = totalPages;
    }
}