package com.codewithfriends.service;

import java.util.Map;
import java.util.List;
import java.util.HashMap;
import java.util.ArrayList;
import org.springframework.stereotype.Component;

import com.codewithfriends.dto.TextOp;

@Component
public class WorkspaceHistory {
    private final Map<String, List<TextOp>> opsByFileType = new HashMap<>();

    public List<TextOp> logForFile(String type) {
        return opsByFileType.computeIfAbsent(type, t -> new ArrayList<>());
    }

    public int revision(String type) {
        return logForFile(type).size();
    }
}