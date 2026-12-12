package app.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class VendorMonthlyReportDto {

    private String month;

    private Integer year;

    private Long totalActions;

    private Long blockedCount;

    private Long unblockedCount;

    private List<VendorActionHistoryDto> history;
}