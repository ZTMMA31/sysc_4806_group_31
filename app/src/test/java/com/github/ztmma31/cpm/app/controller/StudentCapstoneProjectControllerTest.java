package com.github.ztmma31.cpm.app.controller;

import com.github.ztmma31.cpm.app.entities.CapstoneProject;
import com.github.ztmma31.cpm.app.entities.Professor;
import com.github.ztmma31.cpm.app.entities.ProfessorRepository;
import com.github.ztmma31.cpm.app.entities.Program;
import com.github.ztmma31.cpm.app.entities.ReportFile;
import com.github.ztmma31.cpm.app.entities.Student;
import com.github.ztmma31.cpm.app.entities.StudentRepository;
import com.github.ztmma31.cpm.app.service.CapstoneProjectService;
import com.github.ztmma31.cpm.app.service.StudentCapstoneProjectService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

import static com.google.common.truth.Truth.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class StudentCapstoneProjectControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProfessorRepository professorRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private CapstoneProjectService capstoneProjectService;

    @Autowired
    private StudentCapstoneProjectService studentCapstoneProjectService;

    @WithMockUser(username = "test_student", roles = {"STUDENT"})
    @Test
    void submitsReportFile() throws Exception {
        createStudentWithProject();
        byte[] reportContent = new byte[]{1, 2, 3};
        MockMultipartFile report = new MockMultipartFile(
            "file", "report.pdf", MediaType.APPLICATION_PDF_VALUE, reportContent);

        // Submit
        mockMvc.perform(multipart("/student/project/submitReport")
                .file(report)
                .with(csrf()))
            .andExpect(status().is3xxRedirection())
            .andExpect(view().name("redirect:/student/project"));

        // Check
        ReportFile submittedReport = studentCapstoneProjectService
            .getSubmittedReportFile("test_student");
        assertThat(submittedReport).isNotNull();
        assertThat(submittedReport.getName()).isEqualTo("report.pdf");
        assertThat(submittedReport.getFile()).isEqualTo(reportContent);
    }

    @WithMockUser(username = "test_student", roles = {"STUDENT"})
    @Test
    void downloadsSubmittedReportFile() throws Exception {
        createStudentWithProject();
        byte[] reportContent = new byte[]{4, 5, 6};
        ReportFile reportFile = new ReportFile();
        reportFile.setName("report.pdf");
        reportFile.setFile(reportContent);
        studentRepository.findByUsername("test_student").orElseThrow()
            .getProject().setReport(reportFile);
        entityManager.flush();
        entityManager.clear();

        // Download and check
        mockMvc.perform(get("/student/project/report/download"))
            .andExpect(status().isOk())
            .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, containsString("report.pdf")))
            .andExpect(content().contentType(MediaType.APPLICATION_OCTET_STREAM))
            .andExpect(content().bytes(reportContent));
    }

    @WithMockUser(username = "test_student", roles = {"STUDENT"})
    @Test
    void returnsNotFoundWhenStudentHasNoSubmittedReport() throws Exception {
        createStudentWithProject();

        mockMvc.perform(get("/student/project/report/download"))
            .andExpect(status().isNotFound());
    }

    private void createStudentWithProject() {
        professorRepository.save(Professor.of("test_prof", "1234"));
        CapstoneProject project = capstoneProjectService.createProject(
            "Test Project",
            "Project for report controller tests",
            "test_prof",
            Set.of(Program.SOFT_ENG),
            5
        );

        Student student = new Student();
        student.setUsername("test_student");
        student.setPassword("1234");
        student.setProgram(Program.SOFT_ENG);
        student.setProject(project);
        studentRepository.save(student);
        entityManager.flush();
        entityManager.clear();
    }
}
