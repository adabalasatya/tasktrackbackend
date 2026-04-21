package com.example.tasktrack_spring.repository;

import com.example.tasktrack_spring.entity.UserFile;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserFileRepository extends JpaRepository<UserFile, Long> {

    boolean existsByUserIdAndFileId(Long userId, Long fileId);

    List<UserFile> findAllByUserId(Long userId);

    Optional<UserFile> findByUserIdAndFileId(Long userId, Long fileId);

    void deleteAllByFileId(Long fileId);

    void deleteAllByUserId(Long userId);
}
