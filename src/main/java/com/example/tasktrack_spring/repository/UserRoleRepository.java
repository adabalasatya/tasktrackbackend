package com.example.tasktrack_spring.repository;

import com.example.tasktrack_spring.entity.UserRole;
import com.example.tasktrack_spring.entity.UserRoleId;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRoleRepository extends JpaRepository<UserRole, UserRoleId> {

    boolean existsByUserIdAndRoleId(Long userId, Long roleId);

    List<UserRole> findAllByUserId(Long userId);

    void deleteAllByUserId(Long userId);
}
