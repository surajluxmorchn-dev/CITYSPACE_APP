package app.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class VendorDashboardDto {

    private Long totalVendors;

    private Long activeVendors;

    private Long currentlyBlocked;

    private Long actionsThisMonth;
}