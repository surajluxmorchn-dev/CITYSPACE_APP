package app.service;

import java.util.List;

import app.dto.AdminRevenueDto;

public interface AdminRevenueService {

    List<AdminRevenueDto> getRevenueSummary();
}