package com.example.tasktrack_spring.controller;

import com.example.tasktrack_spring.dto.UserFileDto;
import com.example.tasktrack_spring.dto.UserFileRequestDto;
import com.example.tasktrack_spring.service.UserFileService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/users/{userId}/files")
public class UserFileController {

    private final UserFileService userFileService;

    public UserFileController(UserFileService userFileService) {
        this.userFileService = userFileService;
    }

    @PostMapping("/{fileId}")
    public ResponseEntity<UserFileDto> attachFile(
            @PathVariable Long userId,
            @PathVariable Long fileId,
            @RequestBody(required = false) UserFileRequestDto request
    ) {
        String tag = request == null ? null : request.getTag();
        UserFileDto response = userFileService.attachFile(userId, fileId, tag);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public List<UserFileDto> getUserFiles(@PathVariable Long userId) {
        return userFileService.getFilesByUserId(userId);
    }

    @DeleteMapping("/{fileId}")
    public ResponseEntity<Void> removeFile(@PathVariable Long userId, @PathVariable Long fileId) {
        userFileService.removeFile(userId, fileId);
        return ResponseEntity.noContent().build();
    }
}
