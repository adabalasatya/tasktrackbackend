package com.example.tasktrack_spring.service.impl;

import com.example.tasktrack_spring.dto.CsvRowResultDto;
import com.example.tasktrack_spring.dto.CsvUploadResponseDto;
import com.example.tasktrack_spring.dto.CsvUserRowDto;
import com.example.tasktrack_spring.dto.UserDto;
import com.example.tasktrack_spring.dto.UserRequestDto;
import com.example.tasktrack_spring.entity.FileEntity;
import com.example.tasktrack_spring.entity.User;
import com.example.tasktrack_spring.exception.CustomException;
import com.example.tasktrack_spring.mapper.UserMapper;
import com.example.tasktrack_spring.repository.FileRepository;
import com.example.tasktrack_spring.repository.UserFileRepository;
import com.example.tasktrack_spring.repository.UserRepository;
import com.example.tasktrack_spring.repository.UserRoleRepository;
import com.example.tasktrack_spring.service.UserService;
import com.example.tasktrack_spring.util.CsvParserUtil;
import com.example.tasktrack_spring.util.FileStorageUtil;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class UserServiceImpl implements UserService {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");

    private final UserRepository userRepository;
    private final FileRepository fileRepository;
    private final UserFileRepository userFileRepository;
    private final UserRoleRepository userRoleRepository;
    private final CsvParserUtil csvParserUtil;
    private final FileStorageUtil fileStorageUtil;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(
            UserRepository userRepository,
            FileRepository fileRepository,
            UserFileRepository userFileRepository,
            UserRoleRepository userRoleRepository,
            CsvParserUtil csvParserUtil,
            FileStorageUtil fileStorageUtil,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.fileRepository = fileRepository;
        this.userFileRepository = userFileRepository;
        this.userRoleRepository = userRoleRepository;
        this.csvParserUtil = csvParserUtil;
        this.fileStorageUtil = fileStorageUtil;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public UserDto createUser(UserRequestDto request) {
        validateUserRequest(request, null);

        User user = new User();
        applyRequest(user, request);
        return UserMapper.toDto(userRepository.save(user));
    }

    @Override
    public List<UserDto> getAllUsers() {
        return userRepository.findAll().stream().map(UserMapper::toDto).toList();
    }

    @Override
    public UserDto getUserById(Long id) {
        return UserMapper.toDto(getUserEntity(id));
    }

    @Override
    public UserDto updateUser(Long id, UserRequestDto request) {
        validateUserRequest(request, id);

        User user = getUserEntity(id);
        applyRequest(user, request);
        return UserMapper.toDto(userRepository.save(user));
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {
        User user = getUserEntity(id);

        List<FileEntity> uploadedFiles = fileRepository.findAllByUploadedBy(id);
        for (FileEntity fileEntity : uploadedFiles) {
            fileEntity.setUploadedBy(null);
        }
        if (!uploadedFiles.isEmpty()) {
            fileRepository.saveAll(uploadedFiles);
        }

        userFileRepository.deleteAllByUserId(id);
        userRoleRepository.deleteAllByUserId(id);
        userRepository.delete(user);
    }

    @Override
    public CsvUploadResponseDto uploadUsersFromCsv(MultipartFile file) {
        validateCsvFile(file);
        String storagePath = null;
        FileEntity storedCsv = null;
        try {
            storagePath = fileStorageUtil.store(file);
            storedCsv = saveCsvFileMetadata(file, storagePath);

            List<CsvUserRowDto> rows = csvParserUtil.parse(file);
            if (rows.isEmpty()) {
                throw new CustomException(HttpStatus.BAD_REQUEST, "CSV file contains no data rows");
            }

            Set<String> seenEmails = new HashSet<>();
            List<CsvRowResultDto> results = new ArrayList<>();
            int successCount = 0;
            int failureCount = 0;

            for (CsvUserRowDto row : rows) {
                CsvRowResultDto result = processCsvRow(row, seenEmails);
                results.add(result);
                if ("SUCCESS".equals(result.getStatus())) {
                    successCount++;
                } else {
                    failureCount++;
                }
            }

            CsvUploadResponseDto response = new CsvUploadResponseDto();
            response.setTotalRows(rows.size());
            response.setSuccessCount(successCount);
            response.setFailureCount(failureCount);
            response.setResults(results);
            return response;
        } catch (RuntimeException exception) {
            if (storagePath != null) {
                try {
                    fileStorageUtil.deleteIfExists(storagePath);
                } catch (RuntimeException ignored) {
                }
            }
            if (storedCsv != null && storedCsv.getId() != null) {
                fileRepository.deleteById(storedCsv.getId());
            }
            throw exception;
        }
    }

    private CsvRowResultDto processCsvRow(CsvUserRowDto row, Set<String> seenEmails) {
        CsvRowResultDto result = new CsvRowResultDto();
        result.setRowNumber(row.getRowNumber());
        result.setEmail(row.getEmail());

        List<String> errors = validateCsvRow(row, seenEmails);
        if (!errors.isEmpty()) {
            result.setStatus("FAILED");
            result.setMessage(String.join("; ", errors));
            return result;
        }

        User user = new User();
        user.setName(row.getName().trim());
        user.setEmail(normalizeEmail(row.getEmail()));
        user.setPasswordHash(encodePasswordIfPresent(row.getPasswordHash()));
        user.setStatus(normalizeStatus(row.getStatus()));
        User savedUser = userRepository.save(user);

        seenEmails.add(savedUser.getEmail().toLowerCase(Locale.ROOT));
        result.setStatus("SUCCESS");
        result.setMessage("User created");
        result.setUser(UserMapper.toDto(savedUser));
        return result;
    }

    private List<String> validateCsvRow(CsvUserRowDto row, Set<String> seenEmails) {
        List<String> errors = new ArrayList<>();

        if (row.getName() == null || row.getName().isBlank()) {
            errors.add("name is required");
        }

        if (row.getEmail() == null || row.getEmail().isBlank()) {
            errors.add("email is required");
        } else if (!EMAIL_PATTERN.matcher(row.getEmail().trim()).matches()) {
            errors.add("email format is invalid");
        } else {
            String normalizedEmail = normalizeEmail(row.getEmail());
            if (seenEmails.contains(normalizedEmail.toLowerCase(Locale.ROOT))) {
                errors.add("email is duplicated inside CSV");
            }
            if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
                errors.add("email already exists");
            }
        }

        return errors;
    }

    private void validateUserRequest(UserRequestDto request, Long currentUserId) {
        if (request == null) {
            throw new CustomException(HttpStatus.BAD_REQUEST, "Request body is required");
        }

        List<String> errors = new ArrayList<>();
        if (request.getName() == null || request.getName().isBlank()) {
            errors.add("name is required");
        }

        if (request.getEmail() == null || request.getEmail().isBlank()) {
            errors.add("email is required");
        } else if (!EMAIL_PATTERN.matcher(request.getEmail().trim()).matches()) {
            errors.add("email format is invalid");
        } else {
            Optional<User> existingUser = userRepository.findByEmailIgnoreCase(request.getEmail().trim());
            if (existingUser.isPresent() && !existingUser.get().getId().equals(currentUserId)) {
                errors.add("email already exists");
            }
        }

        if (!errors.isEmpty()) {
            throw new CustomException(HttpStatus.BAD_REQUEST, String.join("; ", errors));
        }
    }

    private void validateCsvFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new CustomException(HttpStatus.BAD_REQUEST, "CSV file is required");
        }

        String fileName = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase(Locale.ROOT);
        String contentType = file.getContentType() == null ? "" : file.getContentType().toLowerCase(Locale.ROOT);
        if (!fileName.endsWith(".csv") && !"text/csv".equals(contentType)) {
            throw new CustomException(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Only CSV files are allowed");
        }
    }

    private FileEntity saveCsvFileMetadata(MultipartFile file, String storagePath) {
        FileEntity entity = new FileEntity();
        entity.setFileName(resolveOriginalFileName(file));
        entity.setFileType("text/csv");
        entity.setFileSize(file.getSize());
        entity.setStoragePath(storagePath);
        entity.setUploadedBy(null);
        return fileRepository.save(entity);
    }

    private void applyRequest(User user, UserRequestDto request) {
        user.setName(request.getName().trim());
        user.setEmail(normalizeEmail(request.getEmail()));
        user.setPasswordHash(encodePasswordIfPresent(request.getPasswordHash()));
        user.setStatus(normalizeStatus(request.getStatus()));
    }

    private User getUserEntity(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new CustomException(HttpStatus.NOT_FOUND, "User not found"));
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private String normalizeStatus(String status) {
        if (status == null || status.isBlank()) {
            return "ACTIVE";
        }
        return status.trim().toUpperCase(Locale.ROOT);
    }

    private String blankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private String encodePasswordIfPresent(String value) {
        String normalized = blankToNull(value);
        if (normalized == null) {
            return null;
        }
        return passwordEncoder.encode(normalized);
    }

    private String resolveOriginalFileName(MultipartFile file) {
        String fileName = file.getOriginalFilename();
        if (fileName == null || fileName.isBlank()) {
            return "file.csv";
        }
        return fileName.trim();
    }
}
