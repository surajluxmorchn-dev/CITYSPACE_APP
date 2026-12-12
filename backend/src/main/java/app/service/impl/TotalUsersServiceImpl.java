
package app.service.impl;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import app.dao.TotalUsersDao;
import app.dto.TotalUsersResponse;
import app.dto.DailyUsersResponse;
import app.mapper.TotalUsersMapper;
import app.service.TotalUsersService;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TotalUsersServiceImpl implements TotalUsersService {

    private final TotalUsersDao totalUsersDAO;
    private final TotalUsersMapper totalUsersMapper;

    @Override
    public long getTotalUsers() {
        return totalUsersDAO.countTotalUsers();
    }

    @Override
    public List<TotalUsersResponse> getAllUsers() {
        return totalUsersMapper.toResponseList(
                totalUsersDAO.findAllUsers()
        );
    }

    @Override
    public long getNewUsers(int days) {

        validateDays(days);

        return totalUsersDAO.countNewUsers(days);
    }

    @Override
    public long getActiveUsers() {
        return totalUsersDAO.countActiveUsers();
    }

    @Override
    public List<DailyUsersResponse> getDailyNewUsers(int days) {

        validateDays(days);

        // Get dates that have registrations from database
        List<DailyUsersResponse> databaseResults =
                totalUsersDAO.findDailyNewUsers(days);

        // Convert database result into a Map
        Map<LocalDate, Long> dailyCountMap = databaseResults.stream()
                .collect(Collectors.toMap(
                        DailyUsersResponse::getDate,
                        DailyUsersResponse::getCount,
                        Long::sum
                ));

        // Fill all dates, including dates with zero registrations
        List<DailyUsersResponse> completeResults = new ArrayList<>();

        LocalDate today = LocalDate.now();
        LocalDate startDate = today.minusDays(days - 1);

        for (LocalDate date = startDate;
                !date.isAfter(today);
                date = date.plusDays(1)) {

            long count = dailyCountMap.getOrDefault(date, 0L);

            completeResults.add(
                    new DailyUsersResponse(date, count)
            );
        }

        return completeResults;
    }

    // Common validation method
    private void validateDays(int days) {

        if (days != 7 && days != 30 && days != 90) {

            throw new IllegalArgumentException(
                    "Days must be 7, 30 or 90"
            );
        }
    }
    
 // Calculate returning users percentage
    @Override
    public double getReturningRate() {

        long totalUsers = totalUsersDAO.countTotalUsers();

        if (totalUsers == 0) {
            return 0.0;
        }

        long returningUsers = totalUsersDAO.countReturningUsers();

        return Math.round(
                (returningUsers * 10000.0) / totalUsers
        ) / 100.0;
    }
}
