package com.github.ztmma31.cpm.app.entities;

import org.springframework.data.repository.ListCrudRepository;

import java.util.Optional;

public interface UserRepository extends ListCrudRepository<User, Integer> {

    Optional<User> findByUsername(String username);
}
