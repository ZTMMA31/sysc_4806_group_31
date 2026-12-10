package com.github.ztmma31.cpm.app.entities;

import org.springframework.data.repository.ListCrudRepository;

import java.util.Optional;

public interface CoordinatorRepository extends ListCrudRepository<Coordinator, Long> {

    Optional<Coordinator> findByUsername(String username);
}
