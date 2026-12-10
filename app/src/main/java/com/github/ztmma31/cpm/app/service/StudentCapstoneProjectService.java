package com.github.ztmma31.cpm.app.service;

import com.github.ztmma31.cpm.app.entities.CapstoneProject;
import com.github.ztmma31.cpm.app.entities.CapstoneProjectRepository;
import com.github.ztmma31.cpm.app.entities.Program;
import com.github.ztmma31.cpm.app.entities.ReportFile;
import com.github.ztmma31.cpm.app.entities.Student;
import com.github.ztmma31.cpm.app.entities.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class StudentCapstoneProjectService {

    public enum JoinResult {
        JOINED,
        ALREADY_IN_PROJECT,
        PROGRAM_NOT_ALLOWED,
        PROJECT_FULL
    }

    private final StudentRepository studentRepository;
    private final CapstoneProjectRepository projectRepository;
    private final ReportDeadlineService deadlineService;

    public StudentCapstoneProjectService(
        StudentRepository studentRepository,
        CapstoneProjectRepository projectRepository,
        ReportDeadlineService deadlineService) {
        this.studentRepository = studentRepository;
        this.projectRepository = projectRepository;
        this.deadlineService = deadlineService;
    }

    /// Returns the capstone project that the student is registered to
    public CapstoneProject getProject(String name) {
        return getStudent(name).getProject();
    }

    /// Returns the student with the given username
    public Student getStudent(String name) {
        return studentRepository
            .findByUsername(name)
            .orElseThrow();
    }

    /// Returns projects that accept students from the given program
    public List<CapstoneProject> getProjectsForProgram(Program program) {
        return projectRepository.findAllByAllowedProgramsContains(program);
    }

    /// Applies the student to the project if they meet its program and capacity requirements
    ///
    /// @throws NoSuchElementException if the student or project does not exist
    @Transactional // Force this to be all one transaction to avoid race conditions. This is enough because we are on SQLite with a connection pool of 1 so there is only ever one transaction open at once.
    public JoinResult joinProject(String username, Long projectId) {
        // Find student
        Student student = studentRepository
            .findByUsername(username)
            .orElseThrow();

        CapstoneProject project = projectRepository
            .findById(projectId)
            .orElseThrow();

        if (student.getProject() != null) {
            return JoinResult.ALREADY_IN_PROJECT;
        }

        if (!project.getAllowedPrograms().contains(student.getProgram())) {
            return JoinResult.PROGRAM_NOT_ALLOWED;
        }

        if (project.getStudents().size() >= project.getMaxStudents()) {
            return JoinResult.PROJECT_FULL;
        }

        CapstoneProject oldApplication = student.getAppliedProject();
        if (oldApplication != null) {
            oldApplication.getAppliedStudents().remove(student);
            projectRepository.save(oldApplication);
        }
        student.setAppliedProject(project);
        project.getAppliedStudents().add(student);
        studentRepository.save(student);
        projectRepository.save(project);
        return JoinResult.JOINED;
    }

    @Transactional
    public void submitReport(String username, String reportName, byte[] reportContent) {
        if (reportName == null || reportName.isBlank()) {
            throw new IllegalArgumentException("The uploaded file must have a name.");
        }
        if (reportContent == null || reportContent.length == 0) {
            throw new IllegalArgumentException("The uploaded file is empty.");
        }

        CapstoneProject project = getProject(username);
        if (project == null) {
            throw new IllegalStateException("You are not registered in a project.");
        }

        deadlineService.getEarliestDeadline().ifPresent(deadline -> {
            if (LocalDateTime.now().isAfter(deadline.getDueDate())) {
                throw new IllegalStateException("The report submission deadline has passed for " + deadline.getReportName());
            }
        });

        ReportFile reportFile = new ReportFile();
        reportFile.setName(reportName);
        reportFile.setFile(reportContent);

        project.setReport(reportFile);

        // Cascades to save report file
        projectRepository.save(project);
    }

    /// Returns the report file for this student's project,
    /// or null if the student is not registered in a project or has not submitted a report.
    @Transactional(readOnly = true)
    public ReportFile getSubmittedReportFile(String username) {
        CapstoneProject project = getProject(username);
        if (project == null) {
            return null;
        }

        return project.getReport();
    }
}
