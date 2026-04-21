package com.example.tasktrack_spring.repository;

import com.example.tasktrack_spring.entity.FileEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FileRepository extends JpaRepository<FileEntity, Long> {

    List<FileEntity> findAllByUploadedBy(Long uploadedBy);
}
