package app.dto;

import lombok.Data;

@Data
public class DiscountOfferSummaryDTO {

    private Long totalOffers;

    private Long percentageDiscounts;

    private Long flatRateDiscounts;

    private Long activeOffers;

    private Long inactiveOffers;

    private Long expiredOffers;

    private Long totalRedemptions;
}