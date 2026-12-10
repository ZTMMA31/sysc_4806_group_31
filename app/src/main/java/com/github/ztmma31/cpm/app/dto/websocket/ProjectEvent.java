package com.github.ztmma31.cpm.app.dto.websocket;

import java.util.List;

/// For websockets
public record ProjectEvent(
    long projectId,
    ProjectAction action,
    String title,
    String description,
    String professorUsername,
    List<String> allowedPrograms,
    int maxStudents
) {}
