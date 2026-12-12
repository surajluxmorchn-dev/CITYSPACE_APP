
package app.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import app.dao.AdminRequestDao;
import app.dto.RequestDto;
import app.service.AdminRequestService;

@Service
public class AdminRequestServiceImpl implements AdminRequestService {

    private final AdminRequestDao adminRequestDao;

    public AdminRequestServiceImpl(AdminRequestDao adminRequestDao) {
        this.adminRequestDao = adminRequestDao;
    }

    @Override
    public List<RequestDto> getAdminRequests() {

        return adminRequestDao.getAdminRequests();
    }
}
