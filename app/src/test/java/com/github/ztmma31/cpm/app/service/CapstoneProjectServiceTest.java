package com.github.ztmma31.cpm.app.service;

import com.github.ztmma31.cpm.app.entities.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.util.List;
import java.util.Optional;
import java.util.NoSuchElementException;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CapstoneProjectServiceTest {

    private CapstoneProjectRepository projectRepository;
    private ProfessorRepository professorRepository;
    private StudentRepository studentRepository;
    private CapstoneProjectService service;

    private Professor professor;
    private CapstoneProject project;
    private Student student;

    @BeforeEach
    void setUp() {
        projectRepository = mock(CapstoneProjectRepository.class);
        professorRepository = mock(ProfessorRepository.class);
        studentRepository = mock(StudentRepository.class);

        service = new CapstoneProjectService(
            projectRepository,
            professorRepository,
            studentRepository,
            mock(SimpMessagingTemplate.class)
        );

        professor = mock(Professor.class);
        when(professor.getUsername()).thenReturn("professor1");

        student = mock(Student.class);
        when (student.getUsername()).thenReturn("student1");

        project = new CapstoneProject();
        project.setId(1L);
        project.setTitle("Test Project");
        project.setDescription("Test Description");
        project.setProfessor(professor);
    }

    @Test
    void testCreateProject() {

        when(professorRepository.findByUsername("professor1"))
            .thenReturn(Optional.of(professor));

        when(projectRepository.save(any(CapstoneProject.class)))
            .thenAnswer(invocation -> {
                CapstoneProject savedProject = invocation.getArgument(0);
                if (savedProject.getId() == null) {
                    savedProject.setId(new Random().nextLong());
                }
                return savedProject;
            });


        CapstoneProject result = service.createProject(
            "New Project",
            "Description",
            "professor1",
            Set.of(Program.SOFT_ENG, Program.COMPSYS_ENG),
            12
        );


        assertEquals("New Project", result.getTitle());
        assertEquals("Description", result.getDescription());
        assertEquals(professor, result.getProfessor());
        assertEquals(Set.of(Program.SOFT_ENG, Program.COMPSYS_ENG), result.getAllowedPrograms());
        assertEquals(12, result.getMaxStudents());

        verify(projectRepository).save(result);
    }

    @Test
    void testCreateProjectProfessorNotFound() {
        when(professorRepository.findByUsername("unknown"))
            .thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class, () ->
            service.createProject("Title", "Description", "unknown", Set.of(Program.SOFT_ENG), 8)
        );

        verifyNoInteractions(projectRepository);
    }

    @Test
    void testGetProjectsByProfessor() {
        when(professorRepository.findByUsername("professor1"))
            .thenReturn(Optional.of(professor));

        when(projectRepository.findByProfessor(professor))
            .thenReturn(List.of(project));

        List<CapstoneProject> result =
            service.getProjectsByProfessor("professor1");

        assertEquals(List.of(project), result);

        verify(projectRepository).findByProfessor(professor);
    }

    @Test
    void testGetProjectsByProfessorNotFound() {
        when(professorRepository.findByUsername("unknown"))
            .thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class, () ->
            service.getProjectsByProfessor("unknown")
        );

        verifyNoInteractions(projectRepository);
    }

    @Test
    void testGetProject() {
        when(projectRepository.findById(1L))
            .thenReturn(Optional.of(project));

        CapstoneProject result =
            service.getProject(1L, "professor1");

        assertSame(project, result);
    }

    @Test
    void testGetProjectUnauthorized() {
        when(projectRepository.findById(1L))
            .thenReturn(Optional.of(project));

        assertThrows(SecurityException.class, () ->
            service.getProject(1L, "professor2")
        );
    }

    @Test
    void testGetProjectNotFound() {
        when(projectRepository.findById(1L))
            .thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class, () ->
            service.getProject(1L, "professor1")
        );
    }

    @Test
    void testUpdateProject() {
        when(projectRepository.findById(1L))
            .thenReturn(Optional.of(project));

        when(projectRepository.save(project))
            .thenReturn(project);

        CapstoneProject result = service.updateProject(
            1L,
            "Updated Title",
            "Updated Description",
            "professor1",
            Set.of(Program.AERO_ENG),
            20
        );

        assertEquals("Updated Title", result.getTitle());
        assertEquals("Updated Description", result.getDescription());
        assertEquals(professor, result.getProfessor());
        assertEquals(Set.of(Program.AERO_ENG), result.getAllowedPrograms());
        assertEquals(20, result.getMaxStudents());

        verify(projectRepository).save(project);
    }

    @Test
    void testUpdateProjectUnauthorized() {
        when(projectRepository.findById(1L))
            .thenReturn(Optional.of(project));

        assertThrows(SecurityException.class, () ->
            service.updateProject(
                1L,
                "Updated Title",
                "Updated Description",
                "professor2",
                Set.of(Program.AERO_ENG),
                20
            )
        );

        verify(projectRepository, never()).save(any());

        assertEquals("Test Project", project.getTitle());
        assertEquals("Test Description", project.getDescription());
    }

    @Test
    void testDeleteProject() {
        when(projectRepository.findById(1L))
            .thenReturn(Optional.of(project));

        service.deleteProject(1L, "professor1");

        verify(projectRepository).delete(project);
    }

    @Test
    void testAcceptStudentApplication()
    {
        when(projectRepository.findById(1L))
            .thenReturn(Optional.of(project));

        when(projectRepository.save(project))
            .thenReturn(project);

        when (student.getId()).thenReturn(1L);
        when(studentRepository.findById(1L))
            .thenReturn(Optional.of(student));

        when(studentRepository.save(student))
            .thenReturn(student);
        when(student.getAppliedProject()).thenReturn(project);

        project.getAppliedStudents().add(student);
        service.acceptStudentApplication(1L, 1L, "professor1");
        verify(student).setAppliedProject(null);
        verify(student).setProject(project);
        assertTrue(project.getStudents().contains(student));
        assertTrue(project.getAppliedStudents().isEmpty());
        verify(projectRepository).save(project);
        verify(studentRepository).save(student);
    }

    @Test
    void testStudentMustHaveAppliedToBeAccepted()
    {
        when(projectRepository.findById(1L))
            .thenReturn(Optional.of(project));

        when(projectRepository.save(project))
            .thenReturn(project);

        when (student.getId()).thenReturn(1L);
        when(studentRepository.findById(1L))
            .thenReturn(Optional.of(student));

        when(studentRepository.save(student))
            .thenReturn(student);
        when(student.getAppliedProject()).thenReturn(null);

        service.acceptStudentApplication(1L, 1L, "professor1");
        verify(student, never()).setProject(project);
        assertFalse(project.getStudents().contains(student));
        assertTrue(project.getAppliedStudents().isEmpty());
    }

    @Test
    void testProjectMustNotBeFullToAcceptApplication()
    {
        when(projectRepository.findById(1L))
            .thenReturn(Optional.of(project));

        when(projectRepository.save(project))
            .thenReturn(project);

        when (student.getId()).thenReturn(1L);
        when(studentRepository.findById(1L))
            .thenReturn(Optional.of(student));

        when(studentRepository.save(student))
            .thenReturn(student);
        when(student.getAppliedProject()).thenReturn(project);

        project.setMaxStudents(1);
        project.getStudents().add(mock(Student.class));

        service.acceptStudentApplication(1L, 1L, "professor1");
        verify(student, never()).setProject(project);
        assertFalse(project.getStudents().contains(student));
        assertTrue(project.getAppliedStudents().isEmpty());
    }

    @Test
    void rejectStudentApplication()
    {
        when(projectRepository.findById(1L))
            .thenReturn(Optional.of(project));

        when(projectRepository.save(project))
            .thenReturn(project);

        when (student.getId()).thenReturn(1L);
        when(studentRepository.findById(1L))
            .thenReturn(Optional.of(student));

        when(studentRepository.save(student))
            .thenReturn(student);
        when(student.getAppliedProject()).thenReturn(project);

        project.getAppliedStudents().add(student);
        service.rejectStudentApplication(1L, 1L, "professor1");
        verify(student).setAppliedProject(null);
        verify(student, never()).setProject(project);
        assertFalse(project.getStudents().contains(student));
        assertTrue(project.getAppliedStudents().isEmpty());
        verify(projectRepository).save(project);
        verify(studentRepository).save(student);
    }

    @Test
    void onlyClearAppliedProjectsIfActuallyApplied()
    {
        when(projectRepository.findById(1L))
            .thenReturn(Optional.of(project));

        when(projectRepository.save(project))
            .thenReturn(project);

        when (student.getId()).thenReturn(1L);
        when(studentRepository.findById(1L))
            .thenReturn(Optional.of(student));

        when(studentRepository.save(student))
            .thenReturn(student);
        when(student.getAppliedProject()).thenReturn(null);

        project.getAppliedStudents().add(student);
        service.rejectStudentApplication(1L, 1L, "professor1");
        verify(student, never()).setAppliedProject(null);
        verify(student, never()).setProject(any());
        assertFalse(project.getStudents().contains(student));
        assertTrue(project.getAppliedStudents().isEmpty());
        verify(projectRepository).save(project);
    }
}
