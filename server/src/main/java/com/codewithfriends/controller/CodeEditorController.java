package com.codewithfriends.controller;

import com.codewithfriends.dto.TextOp;
import com.codewithfriends.util.WorkspaceDefaults;
import com.codewithfriends.service.WorkspaceHistory;
import com.codewithfriends.util.OperationalTransform;
import com.codewithfriends.repository.ProjectFileRepository;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;
import java.util.List;
import java.util.UUID;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.transaction.annotation.Transactional;

// Spring Data Redis Imports 
import org.springframework.data.redis.core.StringRedisTemplate;

/* 
handles live operations: when a user types, the server transforms the data, writes it to Redis, and publishes/broadcasts it to everyone subscribed to a specified project. keeps project users in sync.

uses STOMP
*/

@Controller
public class CodeEditorController {

    private static final String KEY_PREFIX = "workspace:";
    private final StringRedisTemplate redis;
    private final WorkspaceHistory history;
    private final ProjectFileRepository files;

    public CodeEditorController(StringRedisTemplate redis, WorkspaceHistory history, ProjectFileRepository files) {
        this.redis = redis;
        this.history = history;
        this.files = files;
    }
    /**
     * store updated code after micro-operation into Redis
     * @param incomingOp incoming micro-operation
     * @return micro-operation object 
     */
    @MessageMapping("/project/{projectId}/update-code")
    @SendTo("/topic/project/{projectId}")
    @Transactional
    public TextOp handleCodeUpdate(@DestinationVariable UUID projectId, TextOp incomingOp) {
        String key = KEY_PREFIX + projectId + ":" + incomingOp.getType();
        // based on the workspace:filetype get the full file string/content
        System.out.println("STOMP op " + incomingOp.getKind() + " " + incomingOp.getType());
        String current = redis.opsForValue().get(key);
        if (current == null) {
            current = files.findByProject_IdAndLanguage(projectId, incomingOp.getType())
                .map(file -> file.getContent())
                .orElseGet(() -> WorkspaceDefaults.forType(incomingOp.getType()));
        }
        // check for insert collision and transform incoming operation index is needed
        // get the file type for the incoming operation
        // if the file does not exist (1st op on that file), create and store it, give new log
        List<TextOp> log = history.logForFile(projectId + ":" + incomingOp.getType());
        TextOp toApply = incomingOp;
        // current file was edited after the client's last revision
        for (TextOp accepted : log) {
            // operation client has not seen
            if(accepted.getRevision() > incomingOp.getBaseRevision()) {
                toApply = OperationalTransform.transform(toApply, accepted);
            }
        }
        int newRevision = log.size() + 1;
        toApply.setBaseRevision(incomingOp.getBaseRevision());
        toApply.setRevision(newRevision);
        // set the correct character indices in the file string in redis cache
        String updatedCode = applyOp(current, toApply);
        redis.opsForValue().set(key, updatedCode);
        files.findByProject_IdAndLanguage(projectId, incomingOp.getType())
        .ifPresent(file -> {
            file.setContent(updatedCode);
            files.save(file);
        });
        log.add(toApply);
        return toApply;
    }
    /**
     * apply insert or delete operation to the content requested. keeps shared notepad in sync between users
     * @param content file content as a string
     * @param op operation object to be applied to content
     * @return updated full content
     */
    private static String applyOp(String content, TextOp op) {
        if ("insert".equals(op.getKind())) {
            String text = op.getText() != null ? op.getText() : "";
            // i : index, insert char after i
            int i = Math.min(Math.max(op.getIndex(), 0), content.length());
            return content.substring(0, i) + text + content.substring(i);
        }
        if ("delete".equals(op.getKind())) {
            int i = Math.min(Math.max(op.getIndex(), 0), content.length());
            int end = Math.min(i + Math.max(op.getLength(), 0), content.length());
            return content.substring(0, i) + content.substring(end);
        }
        return content;
    }

}
