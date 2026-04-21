package com.example.tasktrack_spring.service.impl;

import com.example.tasktrack_spring.dto.FileDto;
import com.example.tasktrack_spring.entity.FileEntity;
import com.example.tasktrack_spring.exception.CustomException;
import com.example.tasktrack_spring.mapper.FileMapper;
import com.example.tasktrack_spring.repository.FileRepository;
import com.example.tasktrack_spring.repository.UserFileRepository;
import com.example.tasktrack_spring.repository.UserRepository;
import com.example.tasktrack_spring.service.FileService;
import com.example.tasktrack_spring.util.FileStorageUtil;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class FileServiceImpl implements FileService {

    private static final Set<String> ALLOWED_TYPES =
            Set.of("image/jpeg", "image/png", "application/pdf", "text/csv");

    private static final Set<String> ALLOWED_EXTENSIONS =
            Set.of(".jpg", ".jpeg", ".png", ".pdf", ".csv");

    private final FileRepository fileRepository;
    private final UserRepository userRepository;
    private final UserFileRepository userFileRepository;
    private final FileStorageUtil fileStorageUtil;
    private final long maxFileSize;

    public FileServiceImpl(
            FileRepository fileRepository,
            UserRepository userRepository,
            UserFileRepository userFileRepository,
            FileStorageUtil fileStorageUtil,
            @Value("${app.file.max-size-bytes:5242880}") long maxFileSize
    ) {
        this.fileRepository = fileRepository;
        this.userRepository = userRepository;
        this.userFileRepository = userFileRepository;
        this.fileStorageUtil = fileStorageUtil;
        this.maxFileSize = maxFileSize;
    }

    @Override
    public FileDto uploadFile(MultipartFile file, Long userId) {
        validateFile(file);
        validateUser(userId);

        String storagePath = null;
        try {
            storagePath = fileStorageUtil.store(file);

            FileEntity entity = new FileEntity();
            entity.setFileName(resolveOriginalFileName(file));
            entity.setFileType(resolveContentType(file));
            entity.setFileSize(file.getSize());
            entity.setStoragePath(storagePath);
            entity.setUploadedBy(userId);

            return FileMapper.toDto(fileRepository.save(entity));
        } catch (RuntimeException exception) {
            if (storagePath != null) {
                try {
                    fileStorageUtil.deleteIfExists(storagePath);
                } catch (RuntimeException ignored) {
                }
            }
            throw exception;
        }
    }

    @Override
    public List<FileDto> uploadMultiple(List<MultipartFile> files, Long userId) {
        if (files == null || files.isEmpty()) {
            throw new CustomException(HttpStatus.BAD_REQUEST, "At least one file is required");
        }

        validateUser(userId);
        for (MultipartFile file : files) {
            validateFile(file);
        }

        return files.stream().map(file -> uploadFile(file, userId)).toList();
    }

    @Override
    public FileDto getFileMetadata(Long id) {
        return FileMapper.toDto(getFileEntity(id));
    }

    @Override
    public Resource downloadFile(Long id) {
        FileEntity entity = getFileEntity(id);
        return fileStorageUtil.loadAsResource(entity.getStoragePath());
    }

    @Override
    public void deleteFile(Long id) {
        FileEntity entity = getFileEntity(id);
        userFileRepository.deleteAllByFileId(id);
        fileRepository.delete(entity);
        fileStorageUtil.deleteIfExists(entity.getStoragePath());
    }

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new CustomException(HttpStatus.BAD_REQUEST, "File is required");
        }

        if (file.getSize() > maxFileSize) {
            throw new CustomException(HttpStatus.PAYLOAD_TOO_LARGE, "File size exceeds the configured limit");
        }

        String contentType = file.getContentType() == null ? "" : file.getContentType().toLowerCase(Locale.ROOT);
        String extension = extractExtension(file.getOriginalFilename());
        if (!ALLOWED_TYPES.contains(contentType) && !ALLOWED_EXTENSIONS.contains(extension)) {
            throw new CustomException(
                    HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                    "Invalid file type. Allowed types: image/jpeg, image/png, application/pdf, text/csv"
            );
        }
    }

    private void validateUser(Long userId) {
        if (userId == null) {
            return;
        }

        boolean exists = userRepository.existsById(userId);
        if (!exists) {
            throw new CustomException(HttpStatus.NOT_FOUND, "Uploader user not found");
        }
    }

    private FileEntity getFileEntity(Long id) {
        return fileRepository.findById(id)
                .orElseThrow(() -> new CustomException(HttpStatus.NOT_FOUND, "File not found"));
    }

    private String resolveOriginalFileName(MultipartFile file) {
        String fileName = file.getOriginalFilename();
        if (fileName == null || fileName.isBlank()) {
            return "file";
        }
        return fileName.trim();
    }

    private String resolveContentType(MultipartFile file) {
        String contentType = file.getContentType();
        if (contentType != null && !contentType.isBlank()) {
            return contentType.toLowerCase(Locale.ROOT);
        }

        String extension = extractExtension(file.getOriginalFilename());
        return switch (extension) {
            case ".jpg", ".jpeg" -> "image/jpeg";
            case ".png" -> "image/png";
            case ".pdf" -> "application/pdf";
            case ".csv" -> "text/csv";
            default -> "application/octet-stream";
        };
    }

    private String extractExtension(String fileName) {
        if (fileName == null) {
            return "";
        }

        int index = fileName.lastIndexOf('.');
        if (index < 0) {
            return "";
        }
        return fileName.substring(index).toLowerCase(Locale.ROOT);
    }
}
