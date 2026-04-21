package com.example.tasktrack_spring.service;

import com.example.tasktrack_spring.dto.AuthRequest;
import com.example.tasktrack_spring.dto.SignupRequest;

public interface AuthService {
    void signup(SignupRequest request);
    String login(AuthRequest request);
}
