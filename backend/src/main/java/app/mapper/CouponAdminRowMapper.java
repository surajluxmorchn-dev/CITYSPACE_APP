package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.entity.Coupon;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class CouponAdminRowMapper implements RowMapper<Coupon> {

    private final CouponRowMapper couponRowMapper;

    @Override
    public Coupon mapRow(ResultSet rs, int rowNum)
            throws SQLException {

        return couponRowMapper.mapRow(rs, rowNum);
    }
}