package com.github.ztmma31.cpm.app.service;

import com.github.ztmma31.cpm.app.entities.CapstoneProject;
import com.github.ztmma31.cpm.app.entities.CapstoneProjectRepository;
import com.github.ztmma31.cpm.app.entities.Professor;
import com.github.ztmma31.cpm.app.entities.Program;
import com.github.ztmma31.cpm.app.entities.ReportDeadline;
import com.github.ztmma31.cpm.app.entities.Student;
import com.github.ztmma31.cpm.app.entities.StudentRepository;
import com.github.ztmma31.cpm.app.service.StudentCapstoneProjectService.JoinResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class StudentCapstoneProjectServiceTest {
    private StudentRepository studentRepository;
    private CapstoneProjectRepository projectRepository;
    private ReportDeadlineService deadlineService;
    private StudentCapstoneProjectService service;

    private Student student;
    private CapstoneProject project;

    @BeforeEach
    void setUp() {
        studentRepository = mock(StudentRepository.class);
        projectRepository = mock(CapstoneProjectRepository.class);
        deadlineService = mock(ReportDeadlineService.class);

        service = new StudentCapstoneProjectService(
            studentRepository,
            projectRepository,
            deadlineService
        );

        Professor professor = mock(Professor.class);
        when(professor.getUsername()).thenReturn("professor1");

        student = new Student();
        student.setUsername("student1");
        student.setProgram(Program.SOFT_ENG);

        project = new CapstoneProject();
        project.setTitle("Test Project");
        project.setDescription("Test Description");
        project.setProfessor(professor);
    }

    @Test
    void testGetProject()
    {
        student.setProject(project);
        when(studentRepository.findByUsername("student1")).thenReturn(Optional.of(student));
        var result = service.getProject(student.getUsername());
        assertSame(project, result);
    }

    @Test
    void testGetNullProject()
    {
        when(studentRepository.findByUsername("student1")).thenReturn(Optional.of(student));
        assertNull(service.getProject(student.getUsername()));
    }

    @Test
    void throwWhenStudentNotFound()
    {
        when(studentRepository.findByUsername("student1")).thenReturn(Optional.empty());
        assertThrows(NoSuchElementException.class, () -> service.getProject(student.getUsername()));
    }

    @Test
    void applyForProjectWhenProgramMatchesAndCapacityIsAvailable() {
        project.getAllowedPrograms().add(Program.SOFT_ENG);
        when(studentRepository.findByUsername("student1")).thenReturn(Optional.of(student));
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));

        assertEquals(JoinResult.JOINED, service.joinProject("student1", 1L));
        assertSame(project, student.getAppliedProject());
        verify(studentRepository).save(student);
    }

    @Test
    void doesNotApplyForProjectWhenProgramDoesNotMatch() {
        project.getAllowedPrograms().add(Program.COMPSYS_ENG);
        when(studentRepository.findByUsername("student1")).thenReturn(Optional.of(student));
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));

        assertEquals(JoinResult.PROGRAM_NOT_ALLOWED, service.joinProject("student1", 1L));
        assertNull(student.getAppliedProject());
        verify(studentRepository, never()).save(student);
    }

    @Test
    void doesNotApplyForProjectWhenItIsFull() {
        project.getAllowedPrograms().add(Program.SOFT_ENG);
        project.setMaxStudents(1);
        project.getStudents().add(new Student());

        when(studentRepository.findByUsername("student1")).thenReturn(Optional.of(student));
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));

        assertEquals(JoinResult.PROJECT_FULL, service.joinProject("student1", 1L));
        assertNull(student.getAppliedProject());
        verify(studentRepository, never()).save(student);
    }

    @Test
    void onlyReturnsProjectsAllowedForTheStudentsProgram() {
        CapstoneProject otherProject = new CapstoneProject();
        otherProject.getAllowedPrograms().add(Program.COMPSYS_ENG);

        project.getAllowedPrograms().add(Program.SOFT_ENG);
        when(projectRepository.findAllByAllowedProgramsContains(Program.SOFT_ENG)).thenReturn(List.of(project));

        assertEquals(List.of(project), service.getProjectsForProgram(Program.SOFT_ENG));
    }

    @Test
    void submitsReportBeforeEarliestDeadline() {
        // Setup deadline
        LocalDateTime futureDeadline = LocalDateTime.now().plusDays(1);
        ReportDeadline deadline = new ReportDeadline();
        deadline.setDueDate(futureDeadline);
        when(deadlineService.getEarliestDeadline()).thenReturn(Optional.of(deadline));

        // Setup student and project
        student.setProject(project);
        when(studentRepository.findByUsername("student1")).thenReturn(Optional.of(student));
        when(projectRepository.save(project)).thenReturn(project);

        // Submit report
        service.submitReport("student1", "report.pdf", new byte[]{1, 2, 3});

        // Check
        assertThat(project.getReport().getName()).isEqualTo("report.pdf");
        assertThat(project.getReport().getFile()).isEqualTo(new byte[]{1, 2, 3});
        verify(projectRepository).save(project);
    }

    @Test
    void rejectsReportAfterEarliestDeadline() {
        // Setup deadline
        ReportDeadline deadline = new ReportDeadline();
        deadline.setDueDate(LocalDateTime.now().minusSeconds(1));
        when(deadlineService.getEarliestDeadline()).thenReturn(Optional.of(deadline));

        // Setup student and project
        student.setProject(project);
        when(studentRepository.findByUsername("student1")).thenReturn(Optional.of(student));

        // Try to submit
        assertThrows(IllegalStateException.class,
            () -> service.submitReport("student1", "report.pdf", new byte[]{1, 2, 3}));

        // Make sure it wasn't saved
        verify(projectRepository, never()).save(project);
    }
}
