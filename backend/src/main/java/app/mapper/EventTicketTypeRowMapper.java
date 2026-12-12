
package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;

import app.entity.EventTicketType;

public class EventTicketTypeRowMapper implements RowMapper<EventTicketType> {

    @Override
    public EventTicketType mapRow(ResultSet rs, int rowNum) throws SQLException {

        EventTicketType ticketType = new EventTicketType();

        ticketType.setTicketTypeId(rs.getLong("ticket_type_id"));
        ticketType.setEventId(rs.getLong("event_id"));
        ticketType.setTicketName(rs.getString("ticket_name"));
        ticketType.setTicketPrice(rs.getBigDecimal("ticket_price"));
        ticketType.setTotalQuantity(rs.getInt("total_quantity"));
        ticketType.setAvailableQuantity(rs.getInt("available_quantity"));
        ticketType.setDescription(rs.getString("description"));
        ticketType.setTicketStatus(rs.getString("ticket_status"));

        return ticketType;
    }
}
