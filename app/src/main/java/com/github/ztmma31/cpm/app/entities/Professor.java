package com.github.ztmma31.cpm.app.entities;

import com.github.ztmma31.cpm.app.UserType;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.OneToMany;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.Set;

// Lombok
@Getter
@Setter
@ToString(callSuper = true)
// JPA
@Entity
@Inheritance(strategy = InheritanceType.JOINED)
public class Professor extends User {

    @OneToMany(mappedBy = "professor", cascade = CascadeType.ALL)
    private Set<CapstoneProject> projects;

    public static Professor of(String username, String password) {
        Professor professor = new Professor();
        professor.setUsername(username);
        professor.setPassword(password);
        return professor;
    }

    @Override
    public UserType getUserType() {
        return UserType.PROFESSOR;
    }
}
