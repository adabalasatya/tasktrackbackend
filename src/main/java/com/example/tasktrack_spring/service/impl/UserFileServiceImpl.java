package com.example.tasktrack_spring.service.impl;

import com.example.tasktrack_spring.dto.FileDto;
import com.example.tasktrack_spring.dto.UserFileDto;
import com.example.tasktrack_spring.entity.FileEntity;
import com.example.tasktrack_spring.entity.UserFile;
import com.example.tasktrack_spring.exception.CustomException;
import com.example.tasktrack_spring.mapper.FileMapper;
import com.example.tasktrack_spring.repository.FileRepository;
import com.example.tasktrack_spring.repository.UserFileRepository;
import com.example.tasktrack_spring.repository.UserRepository;
import com.example.tasktrack_spring.service.UserFileService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserFileServiceImpl implements UserFileService {

    private final UserRepository userRepository;
    private final FileRepository fileRepository;
    private final UserFileRepository userFileRepository;

    public UserFileServiceImpl(
            UserRepository userRepository,
            FileRepository fileRepository,
            UserFileRepository userFileRepository
    ) {
        this.userRepository = userRepository;
        this.fileRepository = fileRepository;
        this.userFileRepository = userFileRepository;
    }

    @Override
    @Transactional
    public UserFileDto attachFile(Long userId, Long fileId, String tag) {
        validateUser(userId);
        FileEntity fileEntity = getFile(fileId);

        if (userFileRepository.existsByUserIdAndFileId(userId, fileId)) {
            throw new CustomException(HttpStatus.CONFLICT, "File is already attached to the user");
        }

        UserFile mapping = new UserFile();
        mapping.setUserId(userId);
        mapping.setFileId(fileId);
        mapping.setTag(normalizeTag(tag));
        return toDto(userFileRepository.save(mapping), fileEntity);
    }

    @Override
    public List<UserFileDto> getFilesByUserId(Long userId) {
        validateUser(userId);
        return userFileRepository.findAllByUserId(userId).stream()
                .map(mapping -> toDto(mapping, getFile(mapping.getFileId())))
                .toList();
    }

    @Override
    @Transactional
    public void removeFile(Long userId, Long fileId) {
        UserFile mapping = userFileRepository.findByUserIdAndFileId(userId, fileId)
                .orElseThrow(() -> new CustomException(HttpStatus.NOT_FOUND, "User-file mapping not found"));
        userFileRepository.delete(mapping);
    }

    private void validateUser(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new CustomException(HttpStatus.NOT_FOUND, "User not found");
        }
    }

    private FileEntity getFile(Long fileId) {
        return fileRepository.findById(fileId)
                .orElseThrow(() -> new CustomException(HttpStatus.NOT_FOUND, "File not found"));
    }

    private UserFileDto toDto(UserFile mapping, FileEntity fileEntity) {
        FileDto fileDto = FileMapper.toDto(fileEntity);
        UserFileDto dto = new UserFileDto();
        dto.setId(mapping.getId());
        dto.setUserId(mapping.getUserId());
        dto.setTag(mapping.getTag());
        dto.setFile(fileDto);
        return dto;
    }

    private String normalizeTag(String tag) {
        if (tag == null || tag.isBlank()) {
            return null;
        }
        return tag.trim();
    }
}
