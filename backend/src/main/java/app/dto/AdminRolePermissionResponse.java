package app.dto;

import java.util.List;

public class AdminRolePermissionResponse {

    private Long roleId;
    private String roleName;
    private List<AdminPermissionResponse> permissions;

    public Long getRoleId() {
        return roleId;
    }

    public void setRoleId(Long roleId) {
        this.roleId = roleId;
    }

    public String getRoleName() {
        return roleName;
    }

    public void setRoleName(String roleName) {
        this.roleName = roleName;
    }

    public List<AdminPermissionResponse> getPermissions() {
        return permissions;
    }

    public void setPermissions(List<AdminPermissionResponse> permissions) {
        this.permissions = permissions;
    }
}