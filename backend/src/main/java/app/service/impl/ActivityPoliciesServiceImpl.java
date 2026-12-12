
package app.service.impl;

import org.springframework.stereotype.Service;

import app.dao.ActivityPoliciesDao;
import app.dto.ActivityPoliciesRequest;
import app.dto.ActivityPoliciesResponse;
import app.service.ActivityPoliciesService;

@Service
public class ActivityPoliciesServiceImpl
        implements ActivityPoliciesService {

    private final ActivityPoliciesDao activityPoliciesDao;

    public ActivityPoliciesServiceImpl(
            ActivityPoliciesDao activityPoliciesDao) {
        this.activityPoliciesDao = activityPoliciesDao;
    }

    @Override
    public ActivityPoliciesResponse savePolicies(
            ActivityPoliciesRequest request) {

        return activityPoliciesDao.savePolicies(request);
    }

    @Override
    public ActivityPoliciesResponse getPoliciesByActivityId(
            String activityId) {

        return activityPoliciesDao.getPoliciesByActivityId(activityId);
    }
}
