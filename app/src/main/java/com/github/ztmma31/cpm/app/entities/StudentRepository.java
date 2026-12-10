package com.github.ztmma31.cpm.app.entities;

import org.springframework.data.repository.ListCrudRepository;

import java.util.List;
import java.util.Optional;

public interface StudentRepository extends ListCrudRepository<Student, Integer> {

    Optional<Student> findByUsername(String username);

    // Students who are not registered in a project
    List<Student> findByProjectIsNull();

    // Students who are not registered in a project, with a username containing the text
    List<Student> findByProjectIsNullAndUsernameContainingIgnoreCase(String username);
}
