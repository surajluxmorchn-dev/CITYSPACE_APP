package app.dto;

public class FeaturedItemSettingsRequest {

    private String category;
    private String regionId;
    private Integer displayCount;
    private Boolean fillEmptySlots;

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
}