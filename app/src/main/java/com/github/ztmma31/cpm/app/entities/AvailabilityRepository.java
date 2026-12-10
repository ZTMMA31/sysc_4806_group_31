package com.github.ztmma31.cpm.app.entities;

import org.springframework.data.repository.ListCrudRepository;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.Collection;
import java.util.List;

public interface AvailabilityRepository
    extends ListCrudRepository<Availability, Long> {

    List<Availability> findByUser(User user);

    void deleteByUser(User user);

    boolean existsByUserAndDayOfWeekAndStartTime(
        User user,
        DayOfWeek dayOfWeek,
        LocalTime startTime
    );

    List<Availability> findByUserIn(Collection<User> users);
}
