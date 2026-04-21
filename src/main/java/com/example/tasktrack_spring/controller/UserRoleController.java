package com.example.tasktrack_spring.controller;

import com.example.tasktrack_spring.dto.RoleDto;
import com.example.tasktrack_spring.service.UserRoleService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/users/{userId}/roles")
public class UserRoleController {

    private final UserRoleService userRoleService;

    public UserRoleController(UserRoleService userRoleService) {
        this.userRoleService = userRoleService;
    }

    @PostMapping("/{roleId}")
    public ResponseEntity<RoleDto> assignRole(@PathVariable Long userId, @PathVariable Long roleId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userRoleService.assignRole(userId, roleId));
    }

    @GetMapping
    public List<RoleDto> getUserRoles(@PathVariable Long userId) {
        return userRoleService.getRolesByUserId(userId);
    }
}
