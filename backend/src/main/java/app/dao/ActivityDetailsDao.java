
package app.dao;

import app.dto.ActivityDetailsRequest;

import app.dto.ActivityDetailsResponseDto;

public interface ActivityDetailsDao {

    int updateActivityDetails(
            String vendorId,
            ActivityDetailsRequest request
    );
	
	
}
