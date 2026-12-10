package com.github.ztmma31.cpm.app.entities;

import com.github.ztmma31.cpm.app.UserType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.jspecify.annotations.Nullable;

@Getter
@Setter
@ToString(callSuper = true)
@Entity
@Inheritance(strategy = InheritanceType.JOINED)
public class Student extends User {

    @Enumerated(EnumType.STRING) // Don't mess up the database if the enum order changes
    @Column(nullable = false) // Affects DDL
    @NotNull // Bean validation before hitting DB
    private Program program;

    /// The project that this student is registered to.
    @ManyToOne
    private @Nullable CapstoneProject project;

    /// The project that this student has applied to, if any.
    @ManyToOne
    private @Nullable CapstoneProject appliedProject;

    public void removeProject() {
        if (this.project != null) {
            this.project = null;
        }
    }

    @Override
    public UserType getUserType() {
        return UserType.STUDENT;
    }
}
