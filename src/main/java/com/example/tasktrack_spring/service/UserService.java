package com.example.tasktrack_spring.service;

import com.example.tasktrack_spring.dto.CsvUploadResponseDto;
import com.example.tasktrack_spring.dto.UserDto;
import com.example.tasktrack_spring.dto.UserRequestDto;
import java.util.List;
import org.springframework.web.multipart.MultipartFile;

public interface UserService {

    UserDto createUser(UserRequestDto request);

    List<UserDto> getAllUsers();

    UserDto getUserById(Long id);

    UserDto updateUser(Long id, UserRequestDto request);

    void deleteUser(Long id);

    CsvUploadResponseDto uploadUsersFromCsv(MultipartFile file);
}
