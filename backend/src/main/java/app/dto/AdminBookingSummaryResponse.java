package app.dto;

import lombok.Data;

@Data
public class AdminBookingSummaryResponse {

    private long events;
    private long tickets;
    private long vendor;
    private long service;
    private long total;
}