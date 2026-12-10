package com.github.ztmma31.cpm.app.entities;

import com.github.ztmma31.cpm.app.UserType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString(callSuper = true)
@Entity
@Inheritance(strategy = InheritanceType.JOINED)
public class Student extends User {

    @Column(nullable = false) // Affects DDL
    @NotNull // Bean validation before hitting DB
    private Program program;

    /// The project that this student is registered to.
    @ManyToOne
    private CapstoneProject project;

    /// The project that this student has applied to, if any.
    @ManyToOne
    private CapstoneProject appliedProject;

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
