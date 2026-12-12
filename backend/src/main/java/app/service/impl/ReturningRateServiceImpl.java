
package app.service.impl;

import org.springframework.stereotype.Service;

import app.dao.ReturningRateDao;
import app.service.ReturningRateService;

@Service
public class ReturningRateServiceImpl implements ReturningRateService {

    private final ReturningRateDao returningRateDAO;

    public ReturningRateServiceImpl(
            ReturningRateDao returningRateDAO) {

        this.returningRateDAO = returningRateDAO;
    }

    // Get returning user percentage
    @Override
    public double getReturningRate() {

        return returningRateDAO.getReturningRate();
    }
}
