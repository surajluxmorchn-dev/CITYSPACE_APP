
package app.dto;

import java.time.LocalDate;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VendorResponse {

    private Long id;
    private String vendorCode;
    private String vendorName;
    private String contactName;
    private String email;
    private String phone;
    private String category;
    private String city;
    private String status;
    private LocalDate joiningDate;
    private Boolean approved;
}
