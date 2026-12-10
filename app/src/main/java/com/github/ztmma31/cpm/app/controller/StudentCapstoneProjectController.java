package com.github.ztmma31.cpm.app.controller;

import com.github.ztmma31.cpm.app.service.StudentCapstoneProjectService;
import com.github.ztmma31.cpm.app.service.StudentCapstoneProjectService.JoinResult;
import jakarta.validation.constraints.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.NoSuchElementException;

@Controller
@RequestMapping("/student/project")
public class StudentCapstoneProjectController {
    private final StudentCapstoneProjectService projectService;
    private static final Logger logger = LoggerFactory.getLogger(StudentCapstoneProjectController.class);

    public StudentCapstoneProjectController(
        StudentCapstoneProjectService projectService) {
        this.projectService = projectService;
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

        return "student/project/project";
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
