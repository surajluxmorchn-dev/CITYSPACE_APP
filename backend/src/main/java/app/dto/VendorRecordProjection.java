package app.dto;

public class VendorRecordProjection {

    private final String vendorId;
    private final String vendorName;
    private final Integer namePriority;

    public VendorRecordProjection(
            String vendorId,
            String vendorName,
            Integer namePriority) {
        this.vendorId = vendorId;
        this.vendorName = vendorName;
        this.namePriority = namePriority;
    }

    public String getVendorId() {
        return vendorId;
    }

    public String getVendorName() {
        return vendorName;
    }

    public Integer getNamePriority() {
        return namePriority;
    }
}
