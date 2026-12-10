package com.github.ztmma31.cpm.app.service;

import com.github.ztmma31.cpm.app.dto.websocket.ProjectAction;
import com.github.ztmma31.cpm.app.dto.websocket.ProjectEvent;
import com.github.ztmma31.cpm.app.entities.*;
import org.springframework.stereotype.Service;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;

@Service
public class CapstoneProjectService {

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

    public void deleteProject(Long id, String username) {

        CapstoneProject project = getProject(id, username);

        projectRepository.delete(project);

        publishProjectEvent(project, ProjectAction.DELETED);
    }

    public void archiveProject(Long id, String username){
        CapstoneProject project = getProject(id, username);

        project.archive();

        if (project.isArchived()) {
            for (Student s : project.getStudents()) {
                s.removeProject();
            }
            project.getStudents().clear();
        }

        projectRepository.save(project);
        publishProjectEvent(project, project.isArchived() ? ProjectAction.ARCHIVED : ProjectAction.UNARCHIVED);
    }

    public void removeStudentFromProject(Long projectId, int studentId, String professorUsername) {
        CapstoneProject project = getProject(projectId, professorUsername);

        Student student = studentRepository.findById(studentId)
            .orElseThrow(() -> new NoSuchElementException("Student not found"));

        project.getStudents().remove(student);
        projectRepository.save(project);

        student.removeProject();
        studentRepository.save(student);
    }

    private void publishProjectEvent(CapstoneProject project, ProjectAction action) {

        List<String> allowedPrograms = project.getAllowedPrograms().stream()
            .map(Program::getDisplayName)
            .toList();

        ProjectEvent event = new ProjectEvent(
            project.getId(),
            action,
            project.getTitle(),
            project.getDescription(),
            project.getProfessor().getUsername(),
            allowedPrograms,
            project.getMaxStudents()
        );

        messagingTemplate.convertAndSend("/topic/projects", event);
    }
}
