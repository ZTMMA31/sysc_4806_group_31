package com.github.ztmma31.cpm.app.controller;

import com.github.ztmma31.cpm.app.entities.Program;
import com.github.ztmma31.cpm.app.entities.ReportFile;
import com.github.ztmma31.cpm.app.service.CapstoneProjectService;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Positive;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.nio.charset.StandardCharsets;
import java.security.Principal;
import java.util.NoSuchElementException;
import java.util.Set;

@Controller
@RequestMapping("/professor/projects")
public class CapstoneProjectController {
    private final CapstoneProjectService projectService;
    private static final Logger logger = LoggerFactory.getLogger(CapstoneProjectController.class);

    public CapstoneProjectController(
        CapstoneProjectService projectService) {
        this.projectService = projectService;
    }

    // List all projects belonging to the professor
    @GetMapping
    public String getProjects(Principal principal, Model model) {
        logger.info("CapstoneProjectController GET on /professor/projects");

        model.addAttribute("projects",
            projectService.getProjectsByProfessor(principal.getName()));

        return "professor/projects/index";
    }

    // Display the project creation form
    @GetMapping("/new")
    public String createProjectForm(Model model) {
        logger.info("CapstoneProjectController GET on /professor/projects/new");

        model.addAttribute("allPrograms", Program.values());

        return "professor/projects/create";
    }

    // Create a new project
    @PostMapping
    public String createProject(
        @RequestParam String title,
        @RequestParam String description,
        @RequestParam @NotEmpty Set<Program> allowedPrograms,
        @RequestParam @Positive int maxStudents,
        Principal principal) {

        logger.info("CapstoneProjectController POST on /professor/projects");
        logger.info("    Title: {}", title);
        logger.info("    Description: {}", description);
        logger.info("    Professor: {}", principal.getName());

        projectService.createProject(
            title, description, principal.getName(), allowedPrograms, maxStudents );

        logger.info("CapstoneProjectController STATUS new project created for professor {}", principal.getName());
        logger.info("CapstoneProjectController REDIRECT to /professor/projects");

        return "redirect:/professor/projects";
    }

    // Display an individual project
    @GetMapping("/{id}")
    public String getProject(
        @PathVariable Long id,
        Principal principal,
        Model model) {

        logger.info("CapstoneProjectController GET on /professor/projects/{}", id);
        logger.info("    Project ID: {}", id);
        logger.info("    Professor: {}", principal.getName());

        model.addAttribute("project",
            projectService.getProject(id, principal.getName()));

        return "professor/projects/details";
    }

    @GetMapping("/{id}/report")
    public ResponseEntity<byte[]> downloadReport(@PathVariable Long id, Principal principal) {
        var reportFileOpt = projectService.getReportFile(id, principal.getName());
        if (reportFileOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        ReportFile reportFile = reportFileOpt.get();
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment() // tell browser to download
                .filename(reportFile.getName(), StandardCharsets.UTF_8).build().toString()) // name
            .contentType(MediaType.APPLICATION_OCTET_STREAM) // any file type
            .body(reportFile.getFile());
    }

    // Display the project editing form
    @GetMapping("/{id}/edit")
    public String editProjectForm(
        @PathVariable Long id,
        Principal principal,
        Model model) {

        logger.info("CapstoneProjectController GET on /professor/projects/{}/edit", id);

        model.addAttribute("project",
            projectService.getProject(id, principal.getName()));

        model.addAttribute("allPrograms", Program.values());

        return "professor/projects/edit";
    }

    // Update an existing project
    @PostMapping("/{id}/edit")
    public String updateProject(
        @PathVariable Long id,
        @RequestParam String title,
        @RequestParam String description,
        @RequestParam @NotEmpty Set<Program> allowedPrograms,
        @RequestParam @Positive int maxStudents,
        Principal principal) {

        logger.info("CapstoneProjectController POST on /professor/projects/{}/edit", id);
        logger.info("    Project ID: {}", id);
        logger.info("    Title: {}", title);
        logger.info("    Description: {}", description);
        logger.info("    Professor: {}", principal.getName());

        projectService.updateProject(
            id, title, description, principal.getName(), allowedPrograms, maxStudents );

        logger.info("CapstoneProjectController STATUS project {} updated for professor {}", id, principal.getName());
        logger.info("CapstoneProjectController REDIRECT to /professor/projects");

        return "redirect:/professor/projects";
    }

    // Delete an existing project
    @PostMapping("/{id}/delete")
    public String deleteProject(
        @PathVariable Long id,
        Principal principal) {

        logger.info("CapstoneProjectController POST on /professor/projects/{}/delete", id);
        logger.info("    Project ID: {}", id);
        logger.info("    Professor: {}", principal.getName());

        projectService.deleteProject(id, principal.getName());

        logger.info("CapstoneProjectController STATUS project {} deleted for professor {}", id, principal.getName());
        logger.info("CapstoneProjectController REDIRECT to /professor/projects");

        return "redirect:/professor/projects";
    }

    @PostMapping("/{id}/archive")
    public String archiveProject(@PathVariable Long id, Principal principal){
        logger.info("CapstoneProjectController POST on /professor/projects/{}/archive", id);
        logger.info("    Project ID: {}", id);
        logger.info("    Professor: {}", principal.getName());

        projectService.toggleArchived(id, principal.getName());

        return "redirect:/professor/projects";
    }

    @PostMapping ("/{projectId}/students/{studentId}/remove")
    public String removeStudentFromProject(@PathVariable Long projectId, @PathVariable long studentId, Principal principal) {
        logger.info("CapstoneProjectController POST on /professor/projects/{}/students/{}/remove", projectId, studentId);
        logger.info("    Project ID: {}", projectId);
        logger.info("    Student ID: {}", studentId);
        logger.info("    Professor: {}", principal.getName());

        projectService.removeStudentFromProject(projectId, studentId, principal.getName());

        logger.info("CapstoneProjectController STATUS student {} removed from project {} for professor {}", studentId, projectId, principal.getName());
        logger.info("CapstoneProjectController REDIRECT to /professor/projects/{}", projectId);

        return "redirect:/professor/projects/" + projectId;
    }

    @PostMapping ("/{projectId}/students/{studentId}/accept")
    public String acceptStudentApplication(@PathVariable Long projectId, @PathVariable Long studentId, Principal principal,
                                           RedirectAttributes redirectAttributes) {
        logger.info("CapstoneProjectController POST on /professor/projects/{}/students/{}/accept", projectId, studentId);
        logger.info("    Project ID: {}", projectId);
        logger.info("    Student ID: {}", studentId);
        logger.info("    Professor: {}", principal.getName());

        CapstoneProjectService.AcceptApplicationResult result;

        try {
            result = projectService.acceptStudentApplication(projectId, studentId, principal.getName());
        }
        catch (NoSuchElementException e) {
            redirectAttributes.addFlashAttribute("message", "The student or project does not exist.");
            return "redirect:/professor/projects/" + projectId;
        }

        switch (result){
            case SUCCESS -> {
                redirectAttributes.addFlashAttribute("message", "The student has been accepted into the project.");
                logger.info("CapstoneProjectController STATUS student {} application accepted to project {} for professor {}", studentId, projectId, principal.getName());
            }
            case STUDENT_NOT_APPLIED -> {
                redirectAttributes.addFlashAttribute("message", "This student is not applied to this project.");
                logger.info("CapstoneProjectController STATUS tried to accept student {} application to project {} by professor {}, but student not applied", studentId, projectId, principal.getName());
            }
            case PROJECT_FULL -> {
                redirectAttributes.addFlashAttribute("message", "The project is already full.");
                logger.info("CapstoneProjectController STATUS tried to accept student {} application to project {} by professor {}, but project already full", studentId, projectId, principal.getName());
            }
        }

        logger.info("CapstoneProjectController REDIRECT to /professor/projects/{}", projectId);

        return "redirect:/professor/projects/" + projectId;
    }

    @PostMapping ("/{projectId}/students/{studentId}/reject")
    public String rejectStudentApplication(@PathVariable Long projectId, @PathVariable Long studentId, Principal principal,
                                           RedirectAttributes redirectAttributes) {
        logger.info("CapstoneProjectController POST on /professor/projects/{}/students/{}/reject", projectId, studentId);
        logger.info("    Project ID: {}", projectId);
        logger.info("    Student ID: {}", studentId);
        logger.info("    Professor: {}", principal.getName());

        CapstoneProjectService.RejectApplicationResult result;

        try {
            result = projectService.rejectStudentApplication(projectId, studentId, principal.getName());
        }
        catch (NoSuchElementException e) {
            redirectAttributes.addFlashAttribute("message", "The student or project does not exist.");
            return "redirect:/professor/projects/" + projectId;
        }

        switch (result){
            case SUCCESS -> {
                redirectAttributes.addFlashAttribute("message", "The student's application has been rejected");
                logger.info("CapstoneProjectController STATUS student {} application rejected to project {} for professor {}", studentId, projectId, principal.getName());
            }
            case STUDENT_NOT_APPLIED -> {
                redirectAttributes.addFlashAttribute("message", "This student is not applied to this project.");
                logger.info("CapstoneProjectController STATUS tried to reject student {} application to project {} by professor {}, but student not applied", studentId, projectId, principal.getName());
            }
        }

        logger.info("CapstoneProjectController REDIRECT to /professor/projects/{}", projectId);

        return "redirect:/professor/projects/" + projectId;
    }
}
