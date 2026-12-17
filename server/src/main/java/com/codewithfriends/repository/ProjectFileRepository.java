package com.codewithfriends.repository;

import com.codewithfriends.entity.ProjectFile;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;
import java.util.List;
import java.util.Optional;

public interface ProjectFileRepository extends JpaRepository<ProjectFile, UUID> {

    List<ProjectFile> findByProject_Id(UUID projectId);
    Optional<ProjectFile> findByProject_IdAndLanguage(UUID projectId, String language);
}