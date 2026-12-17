package com.codewithfriends.controller;

import com.codewithfriends.dto.WorkspaceSnapshot;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import com.codewithfriends.util.WorkspaceDefaults;
import com.codewithfriends.service.WorkspaceHistory;
import com.codewithfriends.entity.ProjectFile;
import com.codewithfriends.repository.ProjectFileRepository;
import org.springframework.web.bind.annotation.PathVariable;
import java.util.UUID;

/*
loads workspace (Redis first, Postgres if Redis empty)
loads all data (fetches all documents) needed from database
uses REST
*/

// cross origin required so vite (port 5174/5173) can fetch port 8080
@RestController
@CrossOrigin(originPatterns = "*")
public class WorkspaceController {

    private static final String KEY_PREFIX = "workspace:";
    private final StringRedisTemplate redis;
    private final WorkspaceHistory history;
    private final ProjectFileRepository files;

    public WorkspaceController(StringRedisTemplate redis, WorkspaceHistory history, ProjectFileRepository files) {
        this.redis = redis;
        this.history = history;
        this.files = files;
    }

    @GetMapping(value="/api/projects/{projectId}/workspace", produces="application/json")
    public WorkspaceSnapshot snapshot(@PathVariable UUID projectId) {
        return new WorkspaceSnapshot(
            read(projectId, "html"),
            read(projectId, "css"),
            read(projectId, "javascript"),
            history.revision(projectId + ":html"),
            history.revision(projectId + ":css"),
            history.revision(projectId + ":javascript")
        );
    }

    private String read(UUID projectId, String type) {
        // check if file info stored in redis cache
        String stored = redis.opsForValue().get(KEY_PREFIX + projectId + ":" + type);
        if (stored != null) return stored;
        // find file by project_id that has correct language and content else return default file for that language.
        return files.findByProject_Id(projectId).stream()
        .filter(file -> type.equals(file.getLanguage()))
        .map(ProjectFile::getContent)
        .findFirst()
        .orElseGet(() -> WorkspaceDefaults.forType(type));
    }
}