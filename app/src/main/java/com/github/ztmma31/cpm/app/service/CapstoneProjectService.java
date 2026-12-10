package com.github.ztmma31.cpm.app.service;

import com.github.ztmma31.cpm.app.dto.websocket.ProjectAction;
import com.github.ztmma31.cpm.app.dto.websocket.ProjectEvent;
import com.github.ztmma31.cpm.app.entities.*;
import org.springframework.stereotype.Service;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.Set;

@Service
public class CapstoneProjectService {
    public enum AcceptApplicationResult{
        SUCCESS,
        STUDENT_NOT_APPLIED,
        PROJECT_FULL
    }

    public enum RejectApplicationResult
    {
        SUCCESS,
        STUDENT_NOT_APPLIED
    }

    private final CapstoneProjectRepository projectRepository;
    private final ProfessorRepository professorRepository;
    private final StudentRepository studentRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public CapstoneProjectService(CapstoneProjectRepository projectRepository, ProfessorRepository professorRepository, StudentRepository studentRepository, SimpMessagingTemplate messagingTemplate) {
        this.projectRepository = projectRepository;
        this.professorRepository = professorRepository;
        this.studentRepository = studentRepository;
        this.messagingTemplate = messagingTemplate;
    }

    /**
     * Creates and saves a new capstone project associated with the
     * professor identified by their username.
     *
     * @param title the title of the project
     * @param description the description of the project
     * @param username the username of the professor creating the project
     * @return the newly created and persisted capstone project
     * @throws NoSuchElementException if the professor does not exist
     */
    public CapstoneProject createProject(
        String title,
        String description,
        String username,
        Set<Program> allowedPrograms,
        int maxStudents
    ) {

        Professor professor = professorRepository
            .findByUsername(username)
            .orElseThrow();

        CapstoneProject project = new CapstoneProject();

        project.setTitle(title);
        project.setDescription(description);
        project.setProfessor(professor);
        project.setAllowedPrograms(allowedPrograms);
        project.setMaxStudents(maxStudents);

        CapstoneProject savedProject = projectRepository.save(project);

        publishProjectEvent(savedProject, ProjectAction.CREATED);

        return savedProject;
    }

    public List<CapstoneProject> getProjectsByProfessor(String username) {

        Professor professor = professorRepository
            .findByUsername(username)
            .orElseThrow();

        return projectRepository.findByProfessor(professor);
    }

    public CapstoneProject getProject(Long id, String expectedProfessorUsername) {

        CapstoneProject project = projectRepository
            .findById(id)
            .orElseThrow();

        if (!project.getProfessor().getUsername().equals(expectedProfessorUsername)) {
            throw new SecurityException("Professor does not own this project");
        }

        return project;
    }

    /// Gets the whole report file
    @Transactional(readOnly = true)
    public Optional<ReportFile> getReportFile(Long id, String expectedProfessorUsername) {
        return Optional.ofNullable(getProject(id, expectedProfessorUsername).getReport());
    }

    public CapstoneProject updateProject(
        Long id,
        String title,
        String description,
        String username,
        Set<Program> allowedPrograms,
        int maxStudents
    ) {

        CapstoneProject project = getProject(id, username);

        project.setTitle(title);
        project.setDescription(description);
        project.setAllowedPrograms(allowedPrograms);
        project.setMaxStudents(maxStudents);

        CapstoneProject savedProject = projectRepository.save(project);

        publishProjectEvent(savedProject, ProjectAction.UPDATED);

        return savedProject;
    }

    @Transactional // Make sure all of this is done automatically (SQLite with pool size 1)
    public void deleteProject(Long id, String username) {

        CapstoneProject project = getProject(id, username);

        // Remove foreign keys from student
        for (Student s : project.getStudents()) {
            s.setProject(null);
        }
        project.getStudents().clear();

        for (Student s : project.getAppliedStudents()) {
            s.setAppliedProject(null);
        }
        project.getAppliedStudents().clear();

        // Build the event before deleting project, and while in transaction
        ProjectEvent event = buildProjectEvent(project, ProjectAction.DELETED);

        projectRepository.delete(project);

        publishProjectEvent(event);
    }

    @Transactional // Make sure all of this is done automatically (SQLite with pool size 1)
    public void toggleArchived(Long id, String username){
        CapstoneProject project = getProject(id, username);

        project.toggleArchived();

        if (project.isArchived()) {
            for (Student s : project.getStudents()) {
                s.setProject(null);
            }
            project.getStudents().clear();

            for (Student s : project.getAppliedStudents()) {
                s.setAppliedProject(null);
            }
            project.getAppliedStudents().clear();
        }

        projectRepository.save(project);
        publishProjectEvent(project, project.isArchived() ? ProjectAction.ARCHIVED : ProjectAction.UNARCHIVED);
    }

    @Transactional // Make sure all of this is done automatically (SQLite with pool size 1)
    public void removeStudentFromProject(Long projectId, long studentId, String professorUsername) {
        CapstoneProject project = getProject(projectId, professorUsername);

        Student student = studentRepository.findById(studentId)
            .orElseThrow(() -> new NoSuchElementException("Student not found"));

        project.getStudents().remove(student);
        projectRepository.save(project);

        student.setProject(null);
        studentRepository.save(student);
    }

    @Transactional
    public AcceptApplicationResult acceptStudentApplication(Long projectId, Long studentId, String professorUsername) {
        CapstoneProject project = getProject(projectId, professorUsername);

        Student student = studentRepository.findById(studentId)
            .orElseThrow(() -> new NoSuchElementException("Student not found"));

        if (student.getAppliedProject() != project) {
            return AcceptApplicationResult.STUDENT_NOT_APPLIED;
        }
        if (project.getStudents().size() >= project.getMaxStudents()) {
            return AcceptApplicationResult.PROJECT_FULL;
        }

        project.addStudent(student);
        project.getAppliedStudents().remove(student);
        projectRepository.save(project);

        student.setAppliedProject(null);
        student.setProject(project);
        studentRepository.save(student);
        return AcceptApplicationResult.SUCCESS;
    }

    @Transactional
    public RejectApplicationResult rejectStudentApplication(Long projectId, Long studentId, String professorUsername) {
        CapstoneProject project = getProject(projectId, professorUsername);

        Student student = studentRepository.findById(studentId)
            .orElseThrow(() -> new NoSuchElementException("Student not found"));

        project.getAppliedStudents().remove(student);
        projectRepository.save(project);

        if (student.getAppliedProject() != project) {
            return RejectApplicationResult.STUDENT_NOT_APPLIED;
        }

        student.setAppliedProject(null);
        studentRepository.save(student);
        return RejectApplicationResult.SUCCESS;
    }

    private void publishProjectEvent(ProjectEvent projectEvent) {
        messagingTemplate.convertAndSend("/topic/projects", projectEvent);
    }

    private void publishProjectEvent(CapstoneProject project, ProjectAction action) {
        messagingTemplate.convertAndSend("/topic/projects", buildProjectEvent(project, action));
    }

    private ProjectEvent buildProjectEvent(CapstoneProject project, ProjectAction action) {

        List<String> allowedPrograms = project.getAllowedPrograms().stream()
            .map(Program::getDisplayName)
            .toList();

        return new ProjectEvent(
            project.getId(),
            action,
            project.getTitle(),
            project.getDescription(),
            project.getProfessor().getUsername(),
            allowedPrograms,
            project.getMaxStudents()
        );
    }
}
