package com.github.ztmma31.cpm.app.entities;

import com.github.ztmma31.cpm.app.UserType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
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

    private String username;

    /// The password hash, actually
    @ToString.Exclude
    private String password;

    public abstract UserType getUserType();
}
