
package app.mapper;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import app.dto.TotalUsersResponse;
import app.entity.User;

@Component
public class TotalUsersMapper {

    public TotalUsersResponse toResponse(User user) {

        TotalUsersResponse response = new TotalUsersResponse();

        response.setUserId(user.getUserId());
        response.setUserName(user.getUserName());
        response.setEmail(user.getEmail());
        response.setUserLocation(user.getUserLocation());
        response.setPhoneno(user.getPhoneno());
        response.setStatus(user.getStatus());
        response.setCreatedAt(user.getCreatedAt());
        response.setRole(user.getRole());

        return response;
    }

    public List<TotalUsersResponse> toResponseList(List<User> users) {

        return users.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }
}
