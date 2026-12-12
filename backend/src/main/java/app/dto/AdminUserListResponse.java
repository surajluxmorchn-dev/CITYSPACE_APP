package app.dto;

import java.util.List;
import lombok.Data;

@Data
public class AdminUserListResponse {

    private Long totalUsers;
    private Long activeMembers;
    private Long inactiveMembers;

    private List<AdminUserResponse> users;
}
