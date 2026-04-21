package com.example.tasktrack_spring.service;

import com.example.tasktrack_spring.dto.FileDto;
import java.util.List;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

public interface FileService {

    FileDto uploadFile(MultipartFile file, Long userId);

    List<FileDto> uploadMultiple(List<MultipartFile> files, Long userId);

    FileDto getFileMetadata(Long id);

    Resource downloadFile(Long id);

    void deleteFile(Long id);
}
