package com.github.ztmma31.cpm.app.service;

import com.github.ztmma31.cpm.app.entities.CapstoneProject;
import com.github.ztmma31.cpm.app.entities.CapstoneProjectRepository;
import com.github.ztmma31.cpm.app.entities.Program;
import com.github.ztmma31.cpm.app.entities.Student;
import com.github.ztmma31.cpm.app.entities.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    public StudentCapstoneProjectService(
        StudentRepository studentRepository,
        CapstoneProjectRepository projectRepository) {
        this.studentRepository = studentRepository;
        this.projectRepository = projectRepository;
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
}
