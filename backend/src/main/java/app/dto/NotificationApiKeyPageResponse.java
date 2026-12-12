package app.dto;

import java.util.List;

import lombok.Data;

@Data
public class NotificationApiKeyPageResponse {

    private List<NotificationApiKeyResponse> content;

    private Integer page;
    private Integer size;

    private Long totalRecords;
    private Integer totalPages;

    private Boolean hasNext;
    private Boolean hasPrevious;
}