
package app.dto;

import app.util.VendorCategory;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VendorListingDto {

    private String vendorId;

    private String businessName;

    private VendorCategory category;

    private String city;

    private String state;

    private boolean visible;
}
