package com.github.ztmma31.cpm.app.controller;

import com.github.ztmma31.cpm.app.entities.ReportDeadline;
import com.github.ztmma31.cpm.app.entities.ReportFile;
import com.github.ztmma31.cpm.app.service.ReportDeadlineService;
import com.github.ztmma31.cpm.app.service.StudentCapstoneProjectService;
import com.github.ztmma31.cpm.app.service.StudentCapstoneProjectService.JoinResult;
import jakarta.validation.constraints.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.Principal;
import java.time.LocalDateTime;
import java.util.NoSuchElementException;

@Controller
@RequestMapping("/student/project")
public class StudentCapstoneProjectController {
    private final StudentCapstoneProjectService projectService;
    private final ReportDeadlineService deadlineService;
    private static final Logger logger = LoggerFactory.getLogger(StudentCapstoneProjectController.class);

    public StudentCapstoneProjectController(
        StudentCapstoneProjectService projectService,
        ReportDeadlineService deadlineService) {
        this.projectService = projectService;
        this.deadlineService = deadlineService;
    }

    @GetMapping
    public String getProject(
        Principal principal,
        Model model) {

        logger.info("StudentCapstoneProjectController GET on /student/project");
        logger.info("    Student: {}", principal.getName());

        var student = projectService.getStudent(principal.getName());
        model.addAttribute("student", student);
        model.addAttribute("project", student.getProject());
        model.addAttribute("appliedProject", student.getAppliedProject());

        // Report deadline info
        ReportDeadline earliestDeadline = deadlineService.getEarliestDeadline().orElse(null);
        model.addAttribute("reportDeadline", earliestDeadline);
        model.addAttribute("reportSubmissionClosed",
            earliestDeadline != null && LocalDateTime.now().isAfter(earliestDeadline.getDueDate()));

        return "student/project/project";
    }

    @PostMapping("/submitReport")
    public String submitReport(
        Principal principal,
        @RequestParam("file") MultipartFile file,
        RedirectAttributes redirectAttributes
    ) {
        if (file.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "No file selected.");
            return "redirect:/student/project";
        }

        byte[] content;
        try {
            content = file.getBytes();
        } catch (IOException e) {
            redirectAttributes.addFlashAttribute("error", "Failed to read file.");
            return "redirect:/student/project";
        }

        String fileName = file.getOriginalFilename();
        if (fileName != null) {
            fileName = fileName.replace('\\', '/');
            fileName = fileName.substring(fileName.lastIndexOf('/') + 1);
        }
        try {
            projectService.submitReport(principal.getName(), fileName, content);
            redirectAttributes.addFlashAttribute("status", "Report submitted.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/student/project";
    }

    @GetMapping("/report/download")
    public ResponseEntity<byte[]> downloadReport(Principal principal) {
        ReportFile reportFile = projectService.getSubmittedReportFile(principal.getName());
        if (reportFile == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                .filename(reportFile.getName(), StandardCharsets.UTF_8).build().toString())
            .contentType(MediaType.APPLICATION_OCTET_STREAM)
            .body(reportFile.getFile());
    }

    @GetMapping("/search")
    public String getAvailableProjects(Principal principal, Model model) {
        logger.info("StudentCapstoneProjectController GET on /student/project/search");
        logger.info("    Student: {}", principal.getName());

        var student = projectService.getStudent(principal.getName());
        model.addAttribute("student", student);
        model.addAttribute("projects", projectService.getProjectsForProgram(student.getProgram()));
        model.addAttribute("project", student.getProject());

        return "student/project/search";
    }

    @PostMapping("/search/{projectId}/join")
    public String joinProject(
        @PathVariable @NotNull Long projectId,
        Principal principal,
        RedirectAttributes redirectAttributes) {

        logger.info("StudentCapstoneProjectController POST join project {}", projectId);

        JoinResult result;
        try {
            result = projectService.joinProject(principal.getName(), projectId);
        } catch (NoSuchElementException e) {
            redirectAttributes.addFlashAttribute("message", "The student or project does not exist.");
            return "redirect:/student/project/search";
        }

        switch (result) {
            case JOINED -> {
                redirectAttributes.addFlashAttribute("message", "You have applied for the project.");
                return "redirect:/student/project";
            }
            case ALREADY_IN_PROJECT -> redirectAttributes.addFlashAttribute("message",
                "You are already registered in a project. If you want to leave your current project, ask the project's professor supervisor.");
            case PROGRAM_NOT_ALLOWED -> redirectAttributes.addFlashAttribute("message",
                "Your program is not eligible to join this project.");
            case PROJECT_FULL -> redirectAttributes.addFlashAttribute("message",
                "This project is full and cannot accept more students.");
        }
        return "redirect:/student/project/search";
    }
}
