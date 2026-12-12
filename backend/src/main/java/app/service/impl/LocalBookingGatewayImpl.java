package app.service.impl;

import java.math.BigDecimal;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import app.service.OffersService.BookingGateway;
import app.service.OffersService.BookingSnapshot;
import app.exception.GlobalExceptionHandler.UnauthorizedException;

@Component
@Profile("local")
public class LocalBookingGatewayImpl implements BookingGateway {

    @Value("${app.local.admin-id}")
    private String localAdminId;

    // ================= ADMIN VALIDATION =================

    @Override
    public void requireAdmin(String adminId) {

        if (adminId == null || adminId.isBlank()) {

            throw new UnauthorizedException(
                    "Admin ID is required");
        }

        if (!localAdminId.equals(adminId)) {

            throw new UnauthorizedException(
                    "Invalid local admin ID");
        }
    }

    // ================= EVENT VALIDATION =================

    @Override
    public void requireEvent(String eventId) {

        throw integrationUnavailable();
    }

    // ================= BOOKING VALIDATION =================

    @Override
    public BookingSnapshot lockBooking(String bookingId) {

        throw integrationUnavailable();
    }

    // ================= REFERRAL VALIDATION =================

    @Override
    public void requireReferralEligibility(
            Long campaignId, String userId) {

        throw integrationUnavailable();
    }

    // ================= RESERVE DISCOUNT =================

    @Override
    public void reserveDiscount(
            String bookingId,
            Long redemptionId,
            BigDecimal discount) {

        throw integrationUnavailable();
    }

    // ================= RELEASE DISCOUNT =================

    @Override
    public void releaseDiscount(
            String bookingId,
            Long redemptionId) {

        throw integrationUnavailable();
    }

    // ================= PAYMENT VALIDATION =================

    @Override
    public void verifySuccessfulPayment(
            String bookingId,
            Long redemptionId,
            BigDecimal payable) {

        throw integrationUnavailable();
    }

    // ================= REFERRAL REWARD =================

    @Override
    public void recordSuccessfulReferral(
            Long campaignId,
            String userId,
            Long redemptionId) {

        throw integrationUnavailable();
    }

    // ================= INTEGRATION EXCEPTION =================

    private IllegalStateException integrationUnavailable() {

        return new IllegalStateException(
                "CitySpace booking, event or payment "
                + "integration is not configured");
    }
}