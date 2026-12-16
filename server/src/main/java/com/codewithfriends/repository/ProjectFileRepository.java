package com.codewithfriends.repository;

import com.codewithfriends.entity.ProjectFile;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface ProjectFileRepository extends JpaRepository<ProjectFile, UUID> {}