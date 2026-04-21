package com.example.tasktrack_spring.mapper;

import com.example.tasktrack_spring.dto.FileDto;
import com.example.tasktrack_spring.entity.FileEntity;

public final class FileMapper {

    private FileMapper() {
    }

    public static FileDto toDto(FileEntity entity) {
        FileDto dto = new FileDto();
        dto.setId(entity.getId());
        dto.setUuid(entity.getUuid());
        dto.setFileName(entity.getFileName());
        dto.setFileType(entity.getFileType());
        dto.setFileSize(entity.getFileSize());
        dto.setStoragePath(entity.getStoragePath());
        dto.setUploadedBy(entity.getUploadedBy());
        dto.setCreatedAt(entity.getCreatedAt());
        return dto;
    }
}
