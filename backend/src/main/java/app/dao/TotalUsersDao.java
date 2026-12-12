
package app.dao;

import java.util.List;

import app.dto.DailyUsersResponse;
import app.entity.User;

public interface TotalUsersDao {

    // Get total number of registered users
    long countTotalUsers();

    // Get all registered users
    List<User> findAllUsers();

    // Get new users based on selected days
    long countNewUsers(int days);

    // Get active users
    long countActiveUsers();

    // Get daily new user registration details
    List<DailyUsersResponse> findDailyNewUsers(int days);
    
    
    // Get users who logged in more than once
    long countReturningUsers();
}
