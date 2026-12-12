
package app.mapper;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.dto.CouponSummaryResponse;



@Component
public class CouponSummaryRowMapper implements RowMapper<CouponSummaryResponse> {

	@Override
	public CouponSummaryResponse mapRow(java.sql.ResultSet rs, int rowNum) throws java.sql.SQLException {

		CouponSummaryResponse response = new CouponSummaryResponse();

		int totalCoupons = rs.getInt("total_coupons");
		int activeCoupons = rs.getInt("active_coupons");
		int expiredCoupons = rs.getInt("expired_coupons");

		response.setTotalCoupons(totalCoupons);
		response.setActiveCoupons(activeCoupons);
		response.setExpiredCoupons(expiredCoupons);

		response.setTotalCouponUsage(rs.getLong("total_coupon_usage"));

		int currentMonth = rs.getInt("current_month_coupons");
		int previousMonth = rs.getInt("previous_month_coupons");

		// Month over month growth
		BigDecimal growth = BigDecimal.ZERO;

		if (previousMonth > 0) {
			growth = BigDecimal.valueOf(((double) (currentMonth - previousMonth) / previousMonth) * 100).setScale(2,
					RoundingMode.HALF_UP);

		} else if (currentMonth > 0) {
			growth = new BigDecimal("100.00");
		}

		response.setMonthOverMonthGrowth(growth);

		// Calculate percentages
		if (totalCoupons > 0) {

			int totalPercentage = 100;

			int activePercentage = BigDecimal.valueOf(activeCoupons).multiply(BigDecimal.valueOf(100))
					.divide(BigDecimal.valueOf(totalCoupons), 0, RoundingMode.HALF_UP).intValue();

			int expiredPercentage = BigDecimal.valueOf(expiredCoupons).multiply(BigDecimal.valueOf(100))
					.divide(BigDecimal.valueOf(totalCoupons), 0, RoundingMode.HALF_UP).intValue();

			response.setTotalCouponsPercentage(totalPercentage);
			response.setActiveCouponsPercentage(activePercentage);
			response.setExpiredCouponPercentage(expiredPercentage);

		} else {

			response.setTotalCouponsPercentage(0);
			response.setActiveCouponsPercentage(0);
			response.setExpiredCouponPercentage(0);
		}

		return response;
	}
}
