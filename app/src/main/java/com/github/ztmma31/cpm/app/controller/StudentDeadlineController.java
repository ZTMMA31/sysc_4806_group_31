package com.github.ztmma31.cpm.app.controller;

import com.github.ztmma31.cpm.app.service.ReportDeadlineService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class StudentDeadlineController {

    private final ReportDeadlineService deadlineService;

    public StudentDeadlineController(ReportDeadlineService deadlineService) { this.deadlineService = deadlineService; }

    @GetMapping("/student/deadlines")
    public String deadlines(Model model) {
        model.addAttribute("deadlines", deadlineService.getAllDeadlines());
        return "student/deadlines";
    }
}
