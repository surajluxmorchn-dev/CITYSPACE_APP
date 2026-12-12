
package app.dao;

import java.time.LocalDateTime;

public interface PutRequestDao {

    int updateRequestStatus(
            String requestId,
            String status,
            LocalDateTime updatedAt,
            String updatedBy
    );
}
