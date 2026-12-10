package com.github.ztmma31.cpm.app.controller;

import com.github.ztmma31.cpm.app.entities.Coordinator;
import com.github.ztmma31.cpm.app.entities.CoordinatorRepository;
import com.github.ztmma31.cpm.app.service.ReportDeadlineService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.time.LocalDateTime;

@Controller
@RequestMapping("/coordinator/deadlines")
public class CoordinatorDeadlineController {

    private final ReportDeadlineService deadlineService;
    private final CoordinatorRepository coordinators;

    public CoordinatorDeadlineController(ReportDeadlineService deadlineService, CoordinatorRepository coordinators) {
        this.deadlineService = deadlineService;
        this.coordinators = coordinators;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("deadlines", deadlineService.getAllDeadlines());
        return "coordinator/deadlines";
    }

    @PostMapping
    public String save(@RequestParam String reportName, @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dueDate,
                       Principal principal, RedirectAttributes redirect) {
        Coordinator coordinator = coordinators.findByUsername(principal.getName()).
            orElseThrow(() -> new AccessDeniedException("A coordinator account is required."));

        try {
            boolean updating = deadlineService.getAllDeadlines().stream()
                .anyMatch(deadline -> deadline.getReportName().equalsIgnoreCase(reportName.trim()));
            deadlineService.saveDeadline(reportName, dueDate, coordinator);
            redirect.addFlashAttribute("status", updating ? "Report deadline updated." : "Report deadline created.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/coordinator/deadlines";
    }
}
