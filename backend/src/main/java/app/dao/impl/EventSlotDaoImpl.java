package app.dao.impl;

import java.util.List;
import java.util.UUID;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Propagation;

import app.dao.EventSlotDao;
import app.entity.EventSlot;
import app.mapper.EventDashboardRowMapper;
import app.mapper.EventSlotRowMapper;
import app.util.SequentialIdGenerator;

@Repository
@Transactional(readOnly = true)
@PropertySource("classpath:sql.properties")
public class EventSlotDaoImpl implements EventSlotDao {
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private EventDashboardRowMapper eventDashboardRowMapper;
	
	@Autowired
	private EventSlotRowMapper mapper;

    @Autowired
    private SequentialIdGenerator sequentialIdGenerator;

    @Value("${events.individual.event.slot.id.max}")
    private String eventSlotIdMaxQuery;

    @Value("${events.individual.event.slot.list}")
    private String eventSlotListQuery;

    @Value("${events.individual.event.slot.find}")
    private String eventSlotFindQuery;

    @Value("${events.individual.event.slot.add}")
    private String eventSlotAddQuery;

    @Value("${events.individual.event.slot.update}")
    private String eventSlotUpdateQuery;

    @Value("${events.individual.event.slot.delete}")
    private String eventSlotDeleteQuery;
	
     	@Value("${event.slot.getByEventAndDate}")
	    private String getByEventAndDateQuery;

	    @Value("${event.slot.insert}")
	    private String insertQuery;

	    @Value("${event.slot.getBySlotId}")
	    private String getBySlotIdQuery;

	    @Value("${event.slot.updateAvailability}")
	    private String updateAvailabilityQuery;

	    @Value("${event.slot.getByEventAndSlotId}")
	    private String getByEventAndSlotIdQuery;

    @Override
    public List<EventSlot> findAll(String vendorId, String eventId) {
        return jdbcTemplate.query(eventSlotListQuery, eventDashboardRowMapper.eventSlotMapper(), vendorId, eventId, eventId);
    }

    @Override
    public EventSlot findById(String vendorId, String eventId, String slotId) {
        return jdbcTemplate.query(
                eventSlotFindQuery,
                eventDashboardRowMapper.eventSlotMapper(),
                vendorId,
                eventId,
                slotId)
                .stream()
                .findFirst()
                .orElse(null);
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public String nextId() {
        return sequentialIdGenerator.nextId("SLT", eventSlotIdMaxQuery);
    }

    @Override
    @Transactional
    public int add(String vendorId, EventSlot entity) {
        return jdbcTemplate.update(
                eventSlotAddQuery,
                entity.getSlotId(),
                entity.getSlotDate(),
                entity.getSlotTime(),
                entity.getTotalCapacity(),
                entity.getTotalCapacity(),
                entity.getStatus(),
                entity.getEndTime(),
                entity.getEventId(),
                vendorId
        );
    }

    @Override
    @Transactional
    public int update(String vendorId, EventSlot entity) {
        return jdbcTemplate.update(
                eventSlotUpdateQuery,
                entity.getSlotDate(),
                entity.getSlotTime(),
                entity.getTotalCapacity(),
                entity.getTotalCapacity(),
                entity.getStatus(),
                entity.getEndTime(),
                vendorId,
                entity.getEventId(),
                entity.getSlotId()
        );
    }

    @Override
    @Transactional
    public int delete(String vendorId, String eventId, String slotId) {
        return jdbcTemplate.update(eventSlotDeleteQuery, vendorId, eventId, slotId);
    }
	
	
	@Override
	    public List<EventSlot> getByEventAndDate(String eventId, String date) {

	        return jdbcTemplate.query(
	                getByEventAndDateQuery,
	                mapper,
	                eventId,
	                date,
	                date
	        );
	    }

	    @Override
	    public EventSlot create(String eventId, EventSlot slot) {

	        String slotId = slot.getSlotId();

	        if (slotId == null || slotId.isBlank()) {
	            slotId = "SLOT-" +
	                    UUID.randomUUID().toString()
	                            .substring(0, 8).toUpperCase();
	        }

	        Integer total = slot.getTotalCapacity() == null
	                ? 0 : slot.getTotalCapacity();

	        Integer available = slot.getAvailableCapacity() == null
	                ? total : slot.getAvailableCapacity();

	        String status = slot.getStatus() == null
	                ? "AVAILABLE" : slot.getStatus();

	        jdbcTemplate.update(
	                insertQuery,
	                slotId,
	                eventId,
	                slot.getSlotDate(),
	                slot.getSlotTime(),
	                total,
	                available,
	                status
	        );

	        List<EventSlot> rows = jdbcTemplate.query(
	                getBySlotIdQuery,
	                mapper,
	                slotId
	        );

	        return rows.isEmpty() ? null : rows.get(0);
	    }

	    @Override
	    public EventSlot updateAvailability(
	            String eventId,
	            String slotId,
	            Integer availableCapacity,
	            String status) {

	        jdbcTemplate.update(
	                updateAvailabilityQuery,
	                availableCapacity,
	                status == null ? "AVAILABLE" : status,
	                eventId,
	                slotId
	        );

	        List<EventSlot> rows = jdbcTemplate.query(
	                getByEventAndSlotIdQuery,
	                mapper,
	                eventId,
	                slotId
	        );

	        return rows.isEmpty() ? null : rows.get(0);
	    }

}

