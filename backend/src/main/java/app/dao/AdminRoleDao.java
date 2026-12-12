package app.dao;

import java.util.List;
import java.util.Optional;

import app.entity.AdminRole;

public interface AdminRoleDao {

    List<AdminRole> getAllRoles(String status, String keyword);

    Optional<AdminRole> getRoleById(Long roleId);

    Optional<AdminRole> getRoleByName(String roleName);

    AdminRole saveRole(AdminRole role);

    boolean updateRole(AdminRole role);

    boolean isRoleAssigned(Long roleId);
    
    boolean deleteRole(Long roleId);

}