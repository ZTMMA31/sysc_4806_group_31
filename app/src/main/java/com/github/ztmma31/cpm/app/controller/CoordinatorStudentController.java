package com.github.ztmma31.cpm.app.controller;

import com.github.ztmma31.cpm.app.entities.Reminder;
import com.github.ztmma31.cpm.app.service.ReminderService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.NoSuchElementException;

// Coordinator page: search for students without a project and send them reminders
@Controller
@RequestMapping("/coordinator/students")
public class CoordinatorStudentController {

    private final ReminderService reminderService;

    public CoordinatorStudentController(ReminderService reminderService) { this.reminderService = reminderService; }

    @GetMapping
    public String list(@RequestParam(required = false) String query, Model model) {
        model.addAttribute("query", query == null ? "" : query);
        model.addAttribute("students", reminderService.findStudentsWithoutProject(query));
        return "coordinator/students";
    }

    @PostMapping("/{studentId}/remind")
    public String remind(@PathVariable long studentId, @RequestParam(required = false) String query, RedirectAttributes redirect) {
        try {
            Reminder sent = reminderService.sendReminder(studentId);
            redirect.addFlashAttribute("status",
                "Reminder sent to " + sent.getStudent().getUsername() + ".");
        } catch (NoSuchElementException | IllegalStateException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return redirectToList(query, redirect);
    }

    @PostMapping("/remind-all")
    public String remindAll(@RequestParam(required = false) String query, RedirectAttributes redirect) {
        int count = reminderService.sendReminderToAll(query);
        redirect.addFlashAttribute("status", "Reminder sent to " + count + " student(s).");
        return redirectToList(query, redirect);
    }

    private String redirectToList(String query, RedirectAttributes redirect) {
        if (query != null && !query.isBlank()) {
            redirect.addAttribute("query", query);
        }
        return "redirect:/coordinator/students";
    }
}
