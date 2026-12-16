package com.codewithfriends.controller;

import com.codewithfriends.dto.WorkspaceSnapshot;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import com.codewithfriends.util.WorkspaceDefaults;
import com.codewithfriends.service.WorkspaceHistory;

// cross origin required so vite (port 5174/5173) can fetch port 8080
@RestController
@CrossOrigin(originPatterns = "*")
public class WorkspaceController {

    private static final String KEY_PREFIX = "workspace:";
    private final StringRedisTemplate redis;
    private final WorkspaceHistory history;

    public WorkspaceController(StringRedisTemplate redis, WorkspaceHistory history) {
        this.redis = redis;
        this.history = history;
    }

    @GetMapping("/api/workspace")
    public WorkspaceSnapshot snapshot() {
        return new WorkspaceSnapshot(
            read("html"),
            read("css"),
            read("javascript"),
            history.revision("html"),
            history.revision("css"),
            history.revision("javascript")
        );
    }

    private String read(String type) {
        String stored = redis.opsForValue().get(KEY_PREFIX + type);
        return stored != null ? stored : WorkspaceDefaults.forType(type);
    }
}