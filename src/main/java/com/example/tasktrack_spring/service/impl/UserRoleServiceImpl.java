package com.example.tasktrack_spring.service.impl;

import com.example.tasktrack_spring.dto.RoleDto;
import com.example.tasktrack_spring.entity.Role;
import com.example.tasktrack_spring.entity.UserRole;
import com.example.tasktrack_spring.exception.CustomException;
import com.example.tasktrack_spring.repository.RoleRepository;
import com.example.tasktrack_spring.repository.UserRepository;
import com.example.tasktrack_spring.repository.UserRoleRepository;
import com.example.tasktrack_spring.service.UserRoleService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserRoleServiceImpl implements UserRoleService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;

    public UserRoleServiceImpl(
            UserRepository userRepository,
            RoleRepository roleRepository,
            UserRoleRepository userRoleRepository
    ) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.userRoleRepository = userRoleRepository;
    }

    @Override
    @Transactional
    public RoleDto assignRole(Long userId, Long roleId) {
        validateUser(userId);
        Role role = getRole(roleId);

        if (userRoleRepository.existsByUserIdAndRoleId(userId, roleId)) {
            throw new CustomException(HttpStatus.CONFLICT, "Role is already assigned to the user");
        }

        UserRole mapping = new UserRole();
        mapping.setUserId(userId);
        mapping.setRoleId(roleId);
        userRoleRepository.save(mapping);
        return toDto(role);
    }

    @Override
    public List<RoleDto> getRolesByUserId(Long userId) {
        validateUser(userId);
        return userRoleRepository.findAllByUserId(userId).stream()
                .map(mapping -> toDto(getRole(mapping.getRoleId())))
                .toList();
    }

    private void validateUser(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new CustomException(HttpStatus.NOT_FOUND, "User not found");
        }
    }

    private Role getRole(Long roleId) {
        return roleRepository.findById(roleId)
                .orElseThrow(() -> new CustomException(HttpStatus.NOT_FOUND, "Role not found"));
    }

    private RoleDto toDto(Role role) {
        RoleDto dto = new RoleDto();
        dto.setId(role.getId());
        dto.setName(role.getName());
        return dto;
    }
}
