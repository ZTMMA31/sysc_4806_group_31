package com.github.ztmma31.cpm.app.controller;

import com.github.ztmma31.cpm.app.service.AvailabilityService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.DayOfWeek;
import java.time.LocalTime;

@Slf4j
@Controller
@RequestMapping("/availability")
public class AvailabilityController {

    private final AvailabilityService availabilityService;

    public AvailabilityController(
        AvailabilityService availabilityService) {

        this.availabilityService = availabilityService;
    }

    // Display the user's availability
    @GetMapping
    public String getAvailability(
        Principal principal, Model model) {

        log.info("AvailabilityController GET on /availability");

        model.addAttribute("availability",
            availabilityService.getAvailability(
                principal.getName()));

        return "availability/index";
    }

    // Add an availability slot
    @PostMapping
    public String addAvailability(
        @RequestParam DayOfWeek dayOfWeek,
        @RequestParam LocalTime startTime,
        Principal principal) {

        log.info("AvailabilityController POST on /availability");

        availabilityService.addAvailability(
            principal.getName(), dayOfWeek, startTime);

        return "redirect:/availability";
    }

    // Remove an availability slot
    @PostMapping("/{id}/delete")
    public String removeAvailability(
        @PathVariable Long id,
        Principal principal) {

        log.info(
            "AvailabilityController POST on /availability/{}/delete",
            id);

        availabilityService.removeAvailability(
            id, principal.getName());

        return "redirect:/availability";
    }
}
