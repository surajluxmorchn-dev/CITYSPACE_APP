package app.entity;

import java.time.LocalDateTime;

public class FeaturedItemSettings {

    private Long id;
    private String category;
    private String regionId;
    private Integer displayCount;
    private Boolean fillEmptySlots;
    private LocalDateTime updatedAt;

    public FeaturedItemSettings() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getRegionId() {
        return regionId;
    }

    public void setRegionId(String regionId) {
        this.regionId = regionId;
    }

    public Integer getDisplayCount() {
        return displayCount;
    }

    public void setDisplayCount(Integer displayCount) {
        this.displayCount = displayCount;
    }

    public Boolean getFillEmptySlots() {
        return fillEmptySlots;
    }

    public void setFillEmptySlots(Boolean fillEmptySlots) {
        this.fillEmptySlots = fillEmptySlots;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}