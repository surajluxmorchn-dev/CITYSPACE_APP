
package app.dao;

public interface ReturningRateDao {

    // Save successful user login history
    void saveLoginHistory(String userId);

    // Calculate returning user percentage
    double getReturningRate();
}
