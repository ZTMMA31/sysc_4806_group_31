package com.github.ztmma31.cpm.app.dto;

public record ProjectEvent(
    Long projectId,
    ProjectAction action,
    String title,
    String description,
    String professorUsername
) {}
