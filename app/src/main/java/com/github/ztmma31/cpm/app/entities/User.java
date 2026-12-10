package com.github.ztmma31.cpm.app.entities;

import com.github.ztmma31.cpm.app.UserType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

// Lombok annotations
@Getter
@Setter
@ToString
// JPA annotations
@Entity
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false) // Affects DDL
    @NotNull // Bean validation before hitting DB
    private String username;

    /// The password hash, actually.
    @ToString.Exclude // Don't log the password hash
    @Column(nullable = false) // Affects DDL
    @NotNull // // Bean validation before hitting DB
    private String password;

    public abstract UserType getUserType();
}
