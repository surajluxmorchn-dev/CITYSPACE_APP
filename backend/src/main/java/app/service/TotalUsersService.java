package app.service;

import java.util.List;

import app.dto.TotalUsersResponse;
import app.dto.DailyUsersResponse;

public interface TotalUsersService {

    long getTotalUsers();

    List<TotalUsersResponse> getAllUsers();

    long getNewUsers(int days);

    long getActiveUsers();

    List<DailyUsersResponse> getDailyNewUsers(int days);

    // Get returning users percentage
    double getReturningRate();
}
