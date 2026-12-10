package com.github.ztmma31.cpm.app.controller;

import com.github.ztmma31.cpm.app.entities.CapstoneProject;
import com.github.ztmma31.cpm.app.entities.Professor;
import com.github.ztmma31.cpm.app.entities.ProfessorRepository;
import com.github.ztmma31.cpm.app.entities.Program;
import com.github.ztmma31.cpm.app.entities.ReportFile;
import com.github.ztmma31.cpm.app.entities.Student;
import com.github.ztmma31.cpm.app.entities.StudentRepository;
import com.github.ztmma31.cpm.app.service.CapstoneProjectService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

import static com.google.common.truth.Truth.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class CapstoneProjectControllerTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ProfessorRepository professorRepository;

    @Autowired
    StudentRepository studentRepository;

    @Autowired
    EntityManager entityManager;

    @Autowired
    CapstoneProjectService capstoneProjectService;

    @WithMockUser(username = "test_prof", roles = {"PROFESSOR"})
    @Test
    void createsAndListsDatabaseProject() throws Exception {

        professorRepository.save(Professor.of("test_prof", "1234"));

        // Create a new project as the test prof
        mockMvc.perform(post("/professor/projects")
                .with(csrf())
                .param("title", "Integration Project")
                .param("description", "Created through the controller")
                .param("allowedPrograms", Program.SOFT_ENG.getInternalName(), Program.COMPSYS_ENG.getInternalName())
                .param("maxStudents", "12"))
            .andExpect(status().is3xxRedirection())
            .andExpect(view().name("redirect:/professor/projects"));

        // Ensure that the project was created and is listed for the test prof

        List<CapstoneProject> projects = capstoneProjectService.getProjectsByProfessor("test_prof");

        assertThat(projects).hasSize(1);
        CapstoneProject project = projects.getFirst();

        assertThat(project.getTitle()).isEqualTo("Integration Project");
        assertThat(project.getAllowedPrograms())
            .containsExactly(Program.SOFT_ENG, Program.COMPSYS_ENG);
        assertThat(project.getMaxStudents()).isEqualTo(12);

        mockMvc.perform(get("/professor/projects"))
            .andExpect(status().isOk())
            .andExpect(view().name("professor/projects/index"));
    }

    @WithMockUser(username = "test_prof", roles = {"PROFESSOR"})
    @Test
    void editsProject() throws Exception {
        CapstoneProject project = saveTestProject();

        // edit
        mockMvc.perform(post("/professor/projects/" + project.getId() + "/edit")
                .with(csrf())
                .param("title", "Updated Project")
                .param("description", "Updated through the controller")
                .param("allowedPrograms", Program.COMPSYS_ENG.getInternalName())
                .param("maxStudents", "8"))
            .andExpect(status().is3xxRedirection())
            .andExpect(view().name("redirect:/professor/projects"));

        // check
        CapstoneProject updatedProject = capstoneProjectService.getProject(project.getId(), "test_prof");
        assertThat(updatedProject.getTitle()).isEqualTo("Updated Project");
        assertThat(updatedProject.getDescription()).isEqualTo("Updated through the controller");
        assertThat(updatedProject.getAllowedPrograms()).containsExactly(Program.COMPSYS_ENG);
        assertThat(updatedProject.getMaxStudents()).isEqualTo(8);
    }

    @WithMockUser(username = "test_prof", roles = {"PROFESSOR"})
    @Test
    void archivesProject() throws Exception {
        CapstoneProject project = saveTestProject();

        // toggle on
        mockMvc.perform(post("/professor/projects/" + project.getId() + "/archive")
                .with(csrf()))
            .andExpect(status().is3xxRedirection())
            .andExpect(view().name("redirect:/professor/projects"));

        // check
        assertThat(capstoneProjectService.getProject(project.getId(), "test_prof").isArchived()).isTrue();

        // toggle off
        mockMvc.perform(post("/professor/projects/" + project.getId() + "/archive")
                .with(csrf()))
            .andExpect(status().is3xxRedirection())
            .andExpect(view().name("redirect:/professor/projects"));

        // check
        assertThat(capstoneProjectService.getProject(project.getId(), "test_prof").isArchived()).isFalse();
    }

    @WithMockUser(username = "test_prof", roles = {"PROFESSOR"})
    @Test
    void removesStudentFromProject() throws Exception {
        CapstoneProject project = saveTestProject();

        // Add student
        Student student = new Student();
        student.setUsername("test_student");
        student.setPassword("1234");
        student.setProgram(Program.SOFT_ENG);
        student.setProject(project);
        student = studentRepository.save(student);
        // Forcefully update the relation with the project
        entityManager.flush();
        entityManager.clear();

        // remove student
        mockMvc.perform(post("/professor/projects/" + project.getId() + "/students/" + student.getId() + "/remove")
                .with(csrf()))
            .andExpect(status().is3xxRedirection())
            .andExpect(view().name("redirect:/professor/projects/" + project.getId()));

        // check
        assertThat(studentRepository.findById(student.getId()).orElseThrow().getProject()).isNull();
    }

    @WithMockUser(username = "test_prof", roles = {"PROFESSOR"})
    @Test
    void deletesProject() throws Exception {
        CapstoneProject project = saveTestProject();

        // Add student to make sure that it doesn't break deleting the project
        Student student = new Student();
        student.setUsername("test_student");
        student.setPassword("1234");
        student.setProgram(Program.SOFT_ENG);
        student.setProject(project);
        student = studentRepository.save(student);
        entityManager.flush();
        entityManager.clear();

        // delete
        mockMvc.perform(post("/professor/projects/" + project.getId() + "/delete")
                .with(csrf()))
            .andExpect(status().is3xxRedirection())
            .andExpect(view().name("redirect:/professor/projects"));

        // check
        assertThat(studentRepository.findById(student.getId()).orElseThrow().getProject()).isNull();
        assertThat(capstoneProjectService.getProjectsByProfessor("test_prof")).isEmpty();
    }

    @WithMockUser(username = "test_prof", roles = {"PROFESSOR"})
    @Test
    void downloadsStudentReport() throws Exception {
        CapstoneProject project = saveTestProject();
        byte[] reportContent = new byte[]{1, 2, 3};
        ReportFile reportFile = new ReportFile();
        reportFile.setName("report.pdf");
        reportFile.setFile(reportContent);
        project.setReport(reportFile);
        entityManager.flush();
        entityManager.clear();

        // Download and check
        mockMvc.perform(get("/professor/projects/" + project.getId() + "/report"))
            .andExpect(status().isOk())
            .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, containsString("report.pdf")))
            .andExpect(content().contentType(MediaType.APPLICATION_OCTET_STREAM))
            .andExpect(content().bytes(reportContent));
    }

    @WithMockUser(username = "test_prof", roles = {"PROFESSOR"})
    @Test
    void returnsNotFoundWhenProjectHasNoReport() throws Exception {
        CapstoneProject project = saveTestProject();

        mockMvc.perform(get("/professor/projects/" + project.getId() + "/report"))
            .andExpect(status().isNotFound());
    }

    private CapstoneProject saveTestProject() {
        professorRepository.save(Professor.of("test_prof", "1234"));

        return capstoneProjectService.createProject(
            "Test Project",
            "Project for controller tests",
            "test_prof",
            Set.of(Program.SOFT_ENG),
            5
        );
    }
}
