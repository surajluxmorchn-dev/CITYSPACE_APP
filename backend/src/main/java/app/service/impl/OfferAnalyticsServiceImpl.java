package app.service.impl;

import java.math.*;
import java.time.*;
import java.util.*;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import jakarta.validation.Validator;
import app.dao.OffersDao;
import app.dto.*;
import app.entity.*;
import app.util.*;
import app.service.OffersService.BookingGateway;
import app.exception.GlobalExceptionHandler.*;

import app.service.OfferAnalyticsService;

@Service
@Validated
@Transactional(isolation = Isolation.READ_COMMITTED)
public class OfferAnalyticsServiceImpl extends CampaignServiceSupport implements OfferAnalyticsService {

    public OfferAnalyticsServiceImpl(OffersDao offersDao, Validator validator,
            ObjectProvider<BookingGateway> gatewayProvider) {
        super(offersDao, validator, gatewayProvider);
    }

    private void validateDateRange(LocalDateTime from, LocalDateTime until) {
        if (from == null || until == null || !until.isAfter(from)) {
            throw new InvalidValidityException("Valid date range required");
        }
    }

    private void validatePagination(int page, int size) {
        if (page < 0 || size < 1 || size > 100 || (long) page * size > Integer.MAX_VALUE) {
            throw new BadRequestException("Invalid pagination");
        }
    }

    @Override
    public OfferAnalyticsDTO getOfferAnalytics(LocalDateTime from, LocalDateTime until) {
        validateDateRange(from, until);
        Map<String, Object> metrics = offersDao.getAnalyticsSummary(from, until, currentDateTime());
        OfferAnalyticsDTO response = new OfferAnalyticsDTO();
        response.setFromDate(from);
        response.setToDate(until);
        response.setRedemptionCount(readLong(metrics, "redemption_count"));
        response.setTotalDiscountGiven(readMoney(metrics, "total_discount"));
        response.setActiveCampaigns(readLong(metrics, "active_campaigns"));
        response.setOrdersUsingCoupons(readLong(metrics, "orders_using_coupons"));
        MonthlyGrowthDTO monthlyGrowth = getMonthlyGrowth(null);
        response.setCurrentMonthRedemptions(monthlyGrowth.getCurrentMonthRedemptions());
        response.setPreviousMonthRedemptions(monthlyGrowth.getPreviousMonthRedemptions());
        response.setRedemptionGrowthPercentage(monthlyGrowth.getRedemptionGrowthPercentage());
        response.setCurrentMonthDiscount(monthlyGrowth.getCurrentMonthDiscount());
        response.setPreviousMonthDiscount(monthlyGrowth.getPreviousMonthDiscount());
        response.setDiscountGrowthPercentage(monthlyGrowth.getDiscountGrowthPercentage());
        response.setConversionRate(null);
        return response;
    }

    @Override
    public List<CampaignPerformanceDTO> getCampaignPerformance(LocalDateTime from, LocalDateTime until,
            CampaignType type) {
        validateDateRange(from, until);
        return offersDao.getCampaignPerformance(from, until, type).stream().map(result -> {
            CampaignPerformanceDTO response = new CampaignPerformanceDTO();
            response.setCampaignId(readLong(result, "campaign_id"));
            response.setCampaignName((String) result.get("campaign_name"));
            response.setCampaignType(CampaignType.valueOf(result.get("campaign_type").toString()));
            response.setDiscountType(DiscountType.valueOf(result.get("discount_type").toString()));
            response.setCampaignStatus(CampaignStatus.valueOf(result.get("status").toString()));
            response.setRedemptionCount(readLong(result, "redemption_count"));
            response.setTotalDiscountGiven(readMoney(result, "total_discount"));
            response.setViewCount(readLong(result, "view_count"));
            response.setConversionRate(null);
            return response;
        }).toList();
    }

    @Override
    public List<RedemptionResponseDTO> getRedemptionReport(LocalDateTime from, LocalDateTime until, CampaignType type,
            int page, int size) {
        validateDateRange(from, until);
        validatePagination(page, size);
        return offersDao.getRedemptionReport(from, until, type, page, size).stream().map(this::toRedemptionResponse).toList();
    }

    // Compare current calendar month metrics with previous calendar month metrics.
    @Override
    public MonthlyGrowthDTO getMonthlyGrowth(CampaignType type) {
        YearMonth month = YearMonth.from(currentDateTime());
        LocalDateTime currentMonthStart = month.atDay(1).atStartOfDay();
        LocalDateTime previousMonthStart = month.minusMonths(1).atDay(1).atStartOfDay(),
                nextMonthStart = month.plusMonths(1).atDay(1).atStartOfDay();
        Map<String, Object> currentMetrics = offersDao.getMonthlyMetrics(currentMonthStart, nextMonthStart, type);
        Map<String, Object> previousMetrics = offersDao.getMonthlyMetrics(previousMonthStart, currentMonthStart, type);
        MonthlyGrowthDTO response = new MonthlyGrowthDTO();
        response.setCampaignType(type);
        response.setCurrentMonth(month.toString());
        response.setPreviousMonth(month.minusMonths(1).toString());
        long currentCount = countCreatedCampaigns(type, currentMonthStart, nextMonthStart), previousCount = countCreatedCampaigns(type, previousMonthStart, currentMonthStart);
        response.setCurrentMonthCampaigns(currentCount);
        response.setPreviousMonthCampaigns(previousCount);
        response.setCampaignGrowthPercentage(calculateGrowth(BigDecimal.valueOf(currentCount), BigDecimal.valueOf(previousCount)));
        response.setCurrentMonthRedemptions(readLong(currentMetrics, "redemption_count"));
        response.setPreviousMonthRedemptions(readLong(previousMetrics, "redemption_count"));
        response.setRedemptionGrowthPercentage(calculateGrowth(BigDecimal.valueOf(response.getCurrentMonthRedemptions()),
                BigDecimal.valueOf(response.getPreviousMonthRedemptions())));
        response.setCurrentMonthDiscount(readMoney(currentMetrics, "total_discount"));
        response.setPreviousMonthDiscount(readMoney(previousMetrics, "total_discount"));
        response.setDiscountGrowthPercentage(calculateGrowth(response.getCurrentMonthDiscount(), response.getPreviousMonthDiscount()));
        response.setCurrentMonthOrders(readLong(currentMetrics, "orders_count"));
        response.setPreviousMonthOrders(readLong(previousMetrics, "orders_count"));
        return response;
    }

    private long countCreatedCampaigns(CampaignType type, LocalDateTime from, LocalDateTime until) {
        if (type != null) {
            return offersDao.countCampaignsCreated(type, from, until);
        }
        long count = 0;
        for (CampaignType t : CampaignType.values()) {
            count += offersDao.countCampaignsCreated(t, from, until);
        }
        return count;
    }

    private String escapeCsv(Object value) {
        String text = value == null ? "" : value.toString();
        if (!text.isEmpty() && ("=+-@\t\r\n".indexOf(text.charAt(0)) >= 0 || text.stripLeading().matches("^[=+@-].*"))) {
            text = "'" + text;
        }
        return "\"" + text.replace("\"", "\"\"") + "\"";
    }

    @Override
    public String exportAnalytics(LocalDateTime from, LocalDateTime until, CampaignType type) {
        validateDateRange(from, until);
        StringBuilder out = new StringBuilder(
                "redemption_id,campaign_id,code,booking_id,discount_amount,redeemed_at\r\n");
        for (int page = 0;; page++) {
            List<CampaignRedemption> rows = offersDao.getRedemptionReport(from, until, type, page, 100);
            for (CampaignRedemption redemption : rows) {
                if (page >= 1000) {
                    throw new BadRequestException("Export too large; select a smaller date range");
                }
                CampaignCode campaign = requireRecord(offersDao.findCampaignCodeById(redemption.getCampaignId()));
                out.append(escapeCsv(redemption.getRedemptionId())).append(',').append(escapeCsv(redemption.getCampaignId())).append(',')
                        .append(escapeCsv(campaign.getCode())).append(',').append(escapeCsv(redemption.getBookingId())).append(',')
                        .append(escapeCsv(redemption.getDiscountAmount())).append(',').append(escapeCsv(redemption.getRedeemedAt())).append("\r\n");
            }
            if (rows.size() < 100) {
                break;
            }
        }
        return out.toString();
    }

    @Override
    public void recordInteraction(CampaignInteractionRequestDTO request, String userId) {
        validateRequest(request);
        requireRecord(offersDao.findCampaignCodeById(request.getCampaignId()));
        if ((userId == null || userId.isBlank())
                && (request.getSessionId() == null || request.getSessionId().isBlank())) {
            throw new BadRequestException("User or session required");
        }
        CampaignInteraction interaction = new CampaignInteraction();
        interaction.setCampaignId(request.getCampaignId());
        interaction.setUserId(userId);
        interaction.setSessionId(request.getSessionId());
        interaction.setInteractionType(request.getInteractionType());
        interaction.setInteractedAt(currentDateTime());
        offersDao.createCampaignInteraction(interaction);
    }
}
