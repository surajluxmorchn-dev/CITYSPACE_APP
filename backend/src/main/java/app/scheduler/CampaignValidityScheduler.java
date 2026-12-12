package app.scheduler;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import app.service.OfferValidityService;
import app.service.CouponUsageService;

@Component
public class CampaignValidityScheduler {

    private static final Logger logger =
            LoggerFactory.getLogger(
                    CampaignValidityScheduler.class);

    @Autowired
    private OfferValidityService offerValidityService;

    @Autowired
    private CouponUsageService couponUsageService;

    // AUTOMATIC CAMPAIGN VALIDITY UPDATE

    @Scheduled(fixedDelay = 60000)
    public void refreshCampaignValidity() {

        try {

            int updatedCount =
                    offerValidityService.refreshValidity();

            if (updatedCount > 0) {
                logger.info(
                        "{} campaign statuses updated",
                        updatedCount);
            }

        } catch (Exception exception) {

            logger.error(
                    "Campaign validity update failed",
                    exception);
        }
    }

    // AUTOMATIC RELEASE OF EXPIRED RESERVATIONS

    @Scheduled(fixedDelay = 60000)
    public void releaseExpiredReservations() {

        try {

            int releasedCount =
                    couponUsageService.releaseExpiredReservations();

            if (releasedCount > 0) {
                logger.info(
                        "{} expired reservations released",
                        releasedCount);
            }

        } catch (Exception exception) {

            logger.error(
                    "Expired reservation release failed",
                    exception);
        }
    }
}