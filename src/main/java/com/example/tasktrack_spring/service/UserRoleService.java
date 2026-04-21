package com.example.tasktrack_spring.service;

import com.example.tasktrack_spring.dto.RoleDto;
import java.util.List;

public interface UserRoleService {

    RoleDto assignRole(Long userId, Long roleId);

    List<RoleDto> getRolesByUserId(Long userId);
}
