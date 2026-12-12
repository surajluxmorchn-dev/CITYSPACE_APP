package app.dto;

import java.util.List;
import lombok.Data;

@Data
public class FailedPaymentPageResponse {

    private List<FailedPayment> failedPayments;

    private Long totalRecords;

    private Integer currentPage;

    private Integer pageSize;

    private Integer totalPages;

    private Boolean hasNext;

    private Boolean hasPrevious;
}