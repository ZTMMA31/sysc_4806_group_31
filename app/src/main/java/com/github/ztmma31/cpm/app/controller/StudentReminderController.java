package com.github.ztmma31.cpm.app.controller;

import com.github.ztmma31.cpm.app.entities.Student;
import com.github.ztmma31.cpm.app.security.CurrentUserService;
import com.github.ztmma31.cpm.app.service.ReminderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

// Student page listing the reminders the coordinator has sent them
@Controller
public class StudentReminderController {

    private final CurrentUserService currentUser;
    private final ReminderService reminderService;
    private static final Logger logger = LoggerFactory.getLogger(StudentReminderController.class);

    public StudentReminderController(CurrentUserService currentUser, ReminderService reminderService) {
        this.currentUser = currentUser;
        this.reminderService = reminderService;
    }

    @GetMapping("/student/reminders")
    public String reminders(Authentication auth, Model model) {
        logger.info("StudentReminderController GET on /student/reminders");
        Student student = currentUser.requireStudent(auth);
        logger.info("    Student: {}", student.getUsername());
        model.addAttribute("reminders", reminderService.getReminders(student));
        return "student/reminders";
    }
}
