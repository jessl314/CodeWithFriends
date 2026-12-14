package com.codewithfriends.controller;

import com.codewithfriends.dto.TextOp;
import com.codewithfriends.util.WorkspaceDefaults;
import com.codewithfriends.util.OperationalTransform;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.HashMap;
import java.util.Map;
// Spring Data Redis Imports 
import org.springframework.data.redis.core.StringRedisTemplate;

@Controller
public class CodeEditorController {

    private static final String KEY_PREFIX = "workspace:";
    private final StringRedisTemplate redis;
    private final Map<String, TextOp> fileTypeLastOp = new HashMap<>();

    public CodeEditorController(StringRedisTemplate redis) {
        this.redis = redis;
    }
    /**
     * store updated code after micro-operation into Redis
     * @param incomingOp incoming micro-operation
     * @return micro-operation object 
     */
    @MessageMapping("/update-code")
    @SendTo("/topic/workspace")
    public TextOp handleCodeUpdate(TextOp incomingOp) {
        String key = KEY_PREFIX + incomingOp.getType();
        // based on the workspace:filetype get the full file string/content
        String current = redis.opsForValue().get(key);
        if (current == null) {
            current = WorkspaceDefaults.forType(incomingOp.getType());
        }
        // check for insert collision and transform incoming operation index is needed
        TextOp last = fileTypeLastOp.get(incomingOp.getType());
        TextOp toApply = incomingOp;
        if (last != null && last.getSenderId() != null && !last.getSenderId().equals(incomingOp.getSenderId())) {
            toApply = OperationalTransform.transform(incomingOp, last);
        }
        // set the correct character indices in the file string in redis cache
        redis.opsForValue().set(key, applyOp(current, toApply));
        fileTypeLastOp.put(incomingOp.getType(), toApply);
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
