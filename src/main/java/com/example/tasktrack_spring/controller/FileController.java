package com.example.tasktrack_spring.controller;

import com.example.tasktrack_spring.dto.FileDto;
import com.example.tasktrack_spring.service.FileService;
import java.util.ArrayList;
import java.util.List;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;

@RestController
@RequestMapping("/files")
public class FileController {

    private final FileService fileService;

    public FileController(FileService fileService) {
        this.fileService = fileService;
    }

    @PostMapping("/upload")
    public ResponseEntity<FileDto> upload(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "userId", required = false) Long userId
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(fileService.uploadFile(file, userId));
    }

    @PostMapping(value = "/upload-multiple", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<List<FileDto>> uploadMultiple(
            MultipartHttpServletRequest request,
            @RequestParam(value = "userId", required = false) Long userId
    ) {
        List<MultipartFile> requestFiles = new ArrayList<>();
        for (List<MultipartFile> partFiles : request.getMultiFileMap().values()) {
            for (MultipartFile multipartFile : partFiles) {
                if (multipartFile != null && !multipartFile.isEmpty()) {
                    requestFiles.add(multipartFile);
                }
            }
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(fileService.uploadMultiple(requestFiles, userId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Resource> download(@PathVariable Long id) {
        FileDto fileMetadata = fileService.getFileMetadata(id);
        Resource resource = fileService.downloadFile(id);

        MediaType mediaType;
        try {
            mediaType = MediaType.parseMediaType(fileMetadata.getFileType());
        } catch (Exception exception) {
            mediaType = MediaType.APPLICATION_OCTET_STREAM;
        }

        String safeFileName = fileMetadata.getFileName().replace("\"", "");
        return ResponseEntity.ok()
                .contentType(mediaType)
                .contentLength(fileMetadata.getFileSize())
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + safeFileName + "\"")
                .body(resource);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        fileService.deleteFile(id);
        return ResponseEntity.noContent().build();
    }
}
