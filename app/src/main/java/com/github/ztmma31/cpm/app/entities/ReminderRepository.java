package com.github.ztmma31.cpm.app.entities;

import org.springframework.data.repository.ListCrudRepository;

import java.util.List;

public interface ReminderRepository extends ListCrudRepository<Reminder, Long> {

    List<Reminder> findByStudentOrderBySentAtDesc(Student student);
}
