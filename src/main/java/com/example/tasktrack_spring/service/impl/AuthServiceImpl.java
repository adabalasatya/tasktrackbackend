package com.example.tasktrack_spring.service.impl;

import com.example.tasktrack_spring.dto.AuthRequest;
import com.example.tasktrack_spring.dto.SignupRequest;
import com.example.tasktrack_spring.entity.User;
import com.example.tasktrack_spring.entity.UserRole;
import com.example.tasktrack_spring.exception.CustomException;
import com.example.tasktrack_spring.repository.UserRepository;
import com.example.tasktrack_spring.repository.UserRoleRepository;
import com.example.tasktrack_spring.security.JwtUtil;
import com.example.tasktrack_spring.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final UserRoleRepository userRoleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthServiceImpl(
            UserRepository userRepository,
            UserRoleRepository userRoleRepository,
            PasswordEncoder passwordEncoder,
            JwtUtil jwtUtil
    ) {
        this.userRepository = userRepository;
        this.userRoleRepository = userRoleRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    @Override
    public void signup(SignupRequest req) {
        validateSignupRequest(req);
        if (userRepository.existsByEmailIgnoreCase(req.getEmail().trim())) {
            throw new CustomException(HttpStatus.CONFLICT, "Email already exists");
        }

        User user = new User();
        user.setName(req.getName().trim());
        user.setEmail(req.getEmail().trim().toLowerCase());
        user.setPhone(normalizePhone(req.getPhone()));
        user.setPasswordHash(passwordEncoder.encode(req.getPassword()));
        user.setStatus("ACTIVE");

        User savedUser = userRepository.save(user);

        UserRole userRole = new UserRole();
        userRole.setUserId(savedUser.getId());
        userRole.setRoleId(3L);
        if (!userRoleRepository.existsByUserIdAndRoleId(savedUser.getId(), 3L)) {
            userRoleRepository.save(userRole);
        }
    }

    @Override
    public String login(AuthRequest req) {
        if (req == null || req.getEmail() == null || req.getEmail().isBlank()
                || req.getPassword() == null || req.getPassword().isBlank()) {
            throw new CustomException(HttpStatus.BAD_REQUEST, "Email and password are required");
        }

        User user = userRepository.findByEmailIgnoreCase(req.getEmail().trim())
                .orElseThrow(() -> new CustomException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));

        if (!passwordEncoder.matches(req.getPassword(), user.getPasswordHash())) {
            throw new CustomException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
        }

        return jwtUtil.generateToken(user.getId(), user.getEmail());
    }

    private void validateSignupRequest(SignupRequest req) {
        if (req == null) {
            throw new CustomException(HttpStatus.BAD_REQUEST, "Request body is required");
        }
        if (req.getName() == null || req.getName().isBlank()) {
            throw new CustomException(HttpStatus.BAD_REQUEST, "Name is required");
        }
        if (req.getEmail() == null || req.getEmail().isBlank()) {
            throw new CustomException(HttpStatus.BAD_REQUEST, "Email is required");
        }
        if (req.getPhone() == null || req.getPhone().isBlank()) {
            throw new CustomException(HttpStatus.BAD_REQUEST, "Phone is required");
        }
        if (req.getPassword() == null || req.getPassword().isBlank()) {
            throw new CustomException(HttpStatus.BAD_REQUEST, "Password is required");
        }
    }

    private String normalizePhone(String phone) {
        return phone == null ? null : phone.trim();
    }
}
