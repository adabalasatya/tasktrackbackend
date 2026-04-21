package com.example.tasktrack_spring.repository;

import com.example.tasktrack_spring.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoleRepository extends JpaRepository<Role, Long> {
}
