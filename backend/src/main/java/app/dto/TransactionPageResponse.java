package app.dto;

import java.util.List;
import lombok.Data;

@Data
public class TransactionPageResponse {

    private List<TransactionResponse> transactions;

    private Long totalRecords;

    private Integer currentPage;

    private Integer pageSize;

    private Integer totalPages;
}