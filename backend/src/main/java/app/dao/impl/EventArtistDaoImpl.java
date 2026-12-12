package app.dao.impl;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import app.dao.EventArtistDao;
import app.entity.EventArtist;
import app.mapper.EventDashboardRowMapper;

@Repository
@Transactional(readOnly = true)
@PropertySource("classpath:sql.properties")
public class EventArtistDaoImpl implements EventArtistDao {
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private EventDashboardRowMapper eventDashboardRowMapper;

    @Value("${events.individual.event.artist.list}")
    private String eventArtistListQuery;

    @Value("${events.individual.event.artist.find}")
    private String eventArtistFindQuery;

    @Value("${events.individual.event.artist.add}")
    private String eventArtistAddQuery;

    @Value("${events.individual.event.artist.update}")
    private String eventArtistUpdateQuery;

    @Value("${events.individual.event.artist.delete}")
    private String eventArtistDeleteQuery;

     @Value("${eventArtists.getAll}")
    private String getAllQuery;

    @Value("${eventArtists.getByEventId}")
    private String getByEventIdQuery;

    @Value("${eventArtists.getById}")
    private String getByIdQuery;

    @Value("${eventArtists.create}")
    private String createQuery;

    @Value("${eventArtists.update}")
    private String updateQuery;

    @Value("${eventArtists.delete}")
    private String deleteQuery;

    private final RowMapper<EventArtist> rowMapper =
            new RowMapper<EventArtist>() {
        @Override
        public EventArtist mapRow(ResultSet rs, int rowNum)
                throws SQLException {

            EventArtist artist = new EventArtist();
            artist.setId(rs.getLong("id"));
            artist.setEventId(rs.getString("event_id"));
            artist.setArtistName(rs.getString("artist_name"));
            artist.setArtistBio(rs.getString("artist_bio"));
            artist.setArtistImage(rs.getString("artist_image"));
            artist.setHighlights(rs.getString("highlights"));

            return artist;
        }
    };

    @Override
    public List<EventArtist> findAll(String vendorId, String eventId) {
        String cleanEventId = (eventId == null || eventId.isBlank()) ? null : eventId;
        return jdbcTemplate.query(
                "SELECT x.* FROM event_artists x LEFT JOIN event e ON e.id = x.event_id " +
                "WHERE (x.vendor_id = ? OR e.vendor_id = ?) AND COALESCE(e.event_status, '') <> 'DELETED' " +
                "AND (? IS NULL OR x.event_id = ?) ORDER BY x.created_at DESC",
                eventDashboardRowMapper.eventArtistMapper(),
                vendorId, vendorId, cleanEventId, cleanEventId
        );
    }

    @Override
    public EventArtist findById(String vendorId, String eventId, Long id) {
        return jdbcTemplate.query(
                "SELECT x.* FROM event_artists x LEFT JOIN event e ON e.id = x.event_id " +
                "WHERE (x.vendor_id = ? OR e.vendor_id = ?) AND COALESCE(e.event_status, '') <> 'DELETED' AND x.id = ?",
                eventDashboardRowMapper.eventArtistMapper(),
                vendorId, vendorId, id)
                .stream()
                .findFirst()
                .orElse(null);
    }

    @Override
    @Transactional
    public int add(String vendorId, EventArtist entity) {
        String cleanEventId = (entity.getEventId() == null || entity.getEventId().isBlank()) ? null : entity.getEventId();
        return jdbcTemplate.update(
                "INSERT INTO event_artists (vendor_id, event_id, artist_name, artist_bio, artist_image, highlights, created_at, updated_at) " +
                "VALUES (?, ?, ?, ?, ?, ?, NOW(), NOW())",
                vendorId,
                cleanEventId,
                entity.getArtistName(),
                entity.getArtistBio(),
                entity.getArtistImage(),
                entity.getHighlights()
        );
    }

    @Override
    @Transactional
    public int update(String vendorId, EventArtist entity) {
        return jdbcTemplate.update(
                "UPDATE event_artists x LEFT JOIN event e ON e.id = x.event_id " +
                "SET x.artist_name = ?, x.artist_bio = ?, x.artist_image = COALESCE(?, x.artist_image), x.highlights = ?, x.updated_at = NOW() " +
                "WHERE (x.vendor_id = ? OR e.vendor_id = ?) AND x.id = ?",
                entity.getArtistName(),
                entity.getArtistBio(),
                entity.getArtistImage(),
                entity.getHighlights(),
                vendorId,
                vendorId,
                entity.getId()
        );
    }

    @Override
    @Transactional
    public int delete(String vendorId, String eventId, Long id) {
        return jdbcTemplate.update(
                "DELETE x FROM event_artists x LEFT JOIN event e ON e.id = x.event_id WHERE (x.vendor_id = ? OR e.vendor_id = ?) AND x.id = ?",
                vendorId, vendorId, id
        );
    }
	
	 @Override
    public List<EventArtist> getAll() {
        return jdbcTemplate.query(getAllQuery, rowMapper);
    }

    @Override
    public List<EventArtist> getByEventId(String eventId) {
        return jdbcTemplate.query(
                getByEventIdQuery, rowMapper, eventId);
    }

    @Override
    public EventArtist getById(Long id) {
        List<EventArtist> artists = jdbcTemplate.query(
                getByIdQuery, rowMapper, id);

        return artists.isEmpty() ? null : artists.get(0);
    }

    @Override
    public String create(EventArtist artist) {
        int result = jdbcTemplate.update(
                createQuery,
                artist.getEventId(),
                artist.getArtistName(),
                artist.getArtistBio(),
                artist.getArtistImage(),
                artist.getHighlights()
        );

        return result > 0
                ? "Artist added successfully"
                : "Artist creation failed";
    }

    @Override
    public String update(Long id, EventArtist artist) {
        int result = jdbcTemplate.update(
                updateQuery,
                artist.getArtistName(),
                artist.getArtistBio(),
                artist.getArtistImage(),
                artist.getHighlights(),
                id
        );

        return result > 0
                ? "Artist updated successfully"
                : "Artist not found";
    }

    @Override
    public String delete(Long id) {
        int result = jdbcTemplate.update(deleteQuery, id);

        return result > 0
                ? "Artist deleted successfully"
                : "Artist not found";
    }

}

