package com.github.ztmma31.cpm.app;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum UserType {
    STUDENT("STUDENT"),
    PROFESSOR("PROFESSOR"),
    COORDINATOR("COORDINATOR");

    /// Name for use internally, e.g. in auth system
    private final String internalName;
}
