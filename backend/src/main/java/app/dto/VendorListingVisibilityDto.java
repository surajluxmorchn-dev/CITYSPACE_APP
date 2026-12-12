
package app.dto;

import app.util.VendorCategory;
import app.util.VendorStatus;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VendorListingVisibilityDto {

    private String vendorId;

    private VendorCategory category;

    private VendorStatus vendorStatus;

    private boolean visible;

    private String message;
}
