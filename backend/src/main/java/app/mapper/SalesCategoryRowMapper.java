package app.mapper;

import app.dto.SalesCategoryRow;
import java.sql.ResultSet;
import java.sql.SQLException;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

/** Maps a single result row from sales.category. */
@Component
public class SalesCategoryRowMapper implements RowMapper<SalesCategoryRow> {

    @Override
    public SalesCategoryRow mapRow(ResultSet rs, int rowNum) throws SQLException {
        SalesCategoryRow row = new SalesCategoryRow();
        row.setCategory(rs.getString("category"));
        row.setSalesAmountInr(rs.getBigDecimal("salesAmountInr"));
        row.setSharePercent(rs.getBigDecimal("sharePercent"));
        return row;
    }
}