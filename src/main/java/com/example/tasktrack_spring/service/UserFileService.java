package com.example.tasktrack_spring.service;

import com.example.tasktrack_spring.dto.UserFileDto;
import java.util.List;

public interface UserFileService {

    UserFileDto attachFile(Long userId, Long fileId, String tag);

    List<UserFileDto> getFilesByUserId(Long userId);

    void removeFile(Long userId, Long fileId);
}
