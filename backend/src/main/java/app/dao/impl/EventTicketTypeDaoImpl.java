
package app.dao.impl;

import java.util.List;
import java.util.ResourceBundle;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import app.dao.EventTicketTypeDao;
import app.entity.EventTicketType;
import app.mapper.EventTicketTypeRowMapper;
import org.springframework.dao.EmptyResultDataAccessException;
import app.exception.ResourceNotFoundException;
@Repository
public class EventTicketTypeDaoImpl implements EventTicketTypeDao {

    private final JdbcTemplate jdbcTemplate;

    private final ResourceBundle sqlProperties =
            ResourceBundle.getBundle("SQL");

    public EventTicketTypeDaoImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<EventTicketType> getTicketTypesByEventId(String eventId) {

        String sql = sqlProperties.getString("GET_TICKET_TYPES_BY_EVENT_ID");

        return jdbcTemplate.query(
                sql,
                new EventTicketTypeRowMapper(),
                eventId
        );
    }


@Override
public EventTicketType getTicketTypeById(String ticketTypeId) {

    String sql = sqlProperties.getString("GET_TICKET_TYPE_BY_ID");

    try {
        return jdbcTemplate.queryForObject(
                sql,
                new EventTicketTypeRowMapper(),
                ticketTypeId
        );

    } catch (EmptyResultDataAccessException ex) {
        throw new ResourceNotFoundException(
                "Ticket type not found with ID: " + ticketTypeId);
    }
}


@Override
public boolean reduceAvailableQuantity(String ticketTypeId, Integer quantity) {

    String sql = sqlProperties.getString("REDUCE_TICKET_QUANTITY");

    int rowsAffected = jdbcTemplate.update(
            sql,
            quantity,
            ticketTypeId,
            quantity
    );

    return rowsAffected > 0;
}


}
