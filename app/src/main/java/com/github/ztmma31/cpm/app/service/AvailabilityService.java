package com.github.ztmma31.cpm.app.service;

import com.github.ztmma31.cpm.app.entities.*;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

@Service
public class AvailabilityService {

    private final AvailabilityRepository availabilityRepository;
    private final UserRepository userRepository;

    public AvailabilityService(
        AvailabilityRepository availabilityRepository,
        UserRepository userRepository) {

        this.availabilityRepository = availabilityRepository;
        this.userRepository = userRepository;
    }

    public List<Availability> getAvailability(String username) {

        User user = userRepository
            .findByUsername(username)
            .orElseThrow();

        return availabilityRepository.findByUser(user);
    }

    public Availability addAvailability(
        String username,
        DayOfWeek dayOfWeek,
        LocalTime startTime) {

        User user = userRepository
            .findByUsername(username)
            .orElseThrow();

        validateTimeSlot(startTime);

        if (availabilityRepository
            .existsByUserAndDayOfWeekAndStartTime(
                user, dayOfWeek, startTime)) {

            throw new IllegalArgumentException(
                "Availability slot already exists");
        }

        Availability availability = new Availability(
            user, dayOfWeek, startTime
        );

        return availabilityRepository.save(availability);
    }

    public void removeAvailability(Long id, String username) {

        Availability availability = availabilityRepository
            .findById(id)
            .orElseThrow();

        if (!availability.getUser().getUsername().equals(username)) {
            throw new SecurityException(
                "User does not own this availability"
            );
        }

        availabilityRepository.delete(availability);
    }

    private void validateTimeSlot(LocalTime startTime) {

        if (startTime == null ||
            startTime.isBefore(LocalTime.of(8, 0)) ||
            startTime.isAfter(LocalTime.of(21, 30)) ||
            startTime.getMinute() % 30 != 0 ||
            startTime.getSecond() != 0 ||
            startTime.getNano() != 0) {

            throw new IllegalArgumentException(
                "Invalid availability time slot");
        }
    }
}
