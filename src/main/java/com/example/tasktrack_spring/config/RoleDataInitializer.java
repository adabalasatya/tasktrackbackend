package com.example.tasktrack_spring.config;

import com.example.tasktrack_spring.entity.Role;
import com.example.tasktrack_spring.repository.RoleRepository;
import java.util.List;
import java.util.Set;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RoleDataInitializer {

    @Bean
    public CommandLineRunner seedRoles(RoleRepository roleRepository) {
        return args -> {
            List<String> defaultRoles = List.of("ADMIN", "MANAGER", "USER");
            Set<String> existingRoleNames = roleRepository.findAll().stream()
                    .map(Role::getName)
                    .map(String::toUpperCase)
                    .collect(java.util.stream.Collectors.toSet());
            for (String roleName : defaultRoles) {
                if (!existingRoleNames.contains(roleName)) {
                    Role role = new Role();
                    role.setName(roleName);
                    roleRepository.save(role);
                }
            }
        };
    }
}
