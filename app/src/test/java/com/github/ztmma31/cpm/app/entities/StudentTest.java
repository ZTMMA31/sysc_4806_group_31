package com.github.ztmma31.cpm.app.entities;

import org.junit.jupiter.api.Test;

import static com.google.common.truth.Truth.assertThat;

class StudentTest {

    @Test
    void storesStudentDetailsAndProjectAssociations() {
        CapstoneProject project = new CapstoneProject();
        CapstoneProject appliedProject = new CapstoneProject();
        Student student = new Student();

        student.setId(1L);
        student.setUsername("student1");
        student.setPassword("secret");
        student.setProgram(Program.SOFT_ENG);
        student.setProject(project);
        student.setAppliedProject(appliedProject);

        assertThat(student.getId()).isEqualTo(1L);
        assertThat(student.getUsername()).isEqualTo("student1");
        assertThat(student.getPassword()).isEqualTo("secret");
        assertThat(student.getProgram()).isEqualTo(Program.SOFT_ENG);
        assertThat(student.getProject()).isSameInstanceAs(project);
        assertThat(student.getAppliedProject()).isSameInstanceAs(appliedProject);
    }

    @Test
    void toStringIncludesStudentDetailsButExcludesPassword() {
        Student student = new Student();
        student.setId(1L);
        student.setUsername("student1");
        student.setPassword("secret");
        student.setProgram(Program.COMPSYS_ENG);

        String str = student.toString();
        assertThat(str).contains("id=1");
        assertThat(str).contains("username=student1");
        assertThat(str).contains("program=COMPSYS_ENG");
        assertThat(str).contains("project=null");
        assertThat(str).contains("appliedProject=null");
        assertThat(student.toString()).doesNotContain("secret");
    }
}
