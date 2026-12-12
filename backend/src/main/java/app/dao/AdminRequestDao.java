
package app.dao;

import java.util.List;

import app.dto.RequestDto;

public interface AdminRequestDao {

    List<RequestDto> getAdminRequests();

}
