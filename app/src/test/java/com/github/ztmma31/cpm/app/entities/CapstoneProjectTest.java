package com.github.ztmma31.cpm.app.entities;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static com.google.common.truth.Truth.assertThat;

class CapstoneProjectTest {

    @Test
    void storesProjectDetailsAndRelationships() {
        Professor professor = new Professor();
        Student student = new Student();
        Student appliedStudent = new Student();
        CapstoneProject project = new CapstoneProject();

        project.setId(1L);
        project.setTitle("Test Project");
        project.setDescription("Project description");
        project.setProfessor(professor);
        project.setStudents(Set.of(student));
        project.setAppliedStudents(Set.of(appliedStudent));

        assertThat(project.getId()).isEqualTo(1L);
        assertThat(project.getTitle()).isEqualTo("Test Project");
        assertThat(project.getDescription()).isEqualTo("Project description");
        assertThat(project.getProfessor()).isSameInstanceAs(professor);
        assertThat(project.getStudents()).containsExactly(student);
        assertThat(project.getAppliedStudents()).containsExactly(appliedStudent);
    }

    @Test
    void toStringIncludesProjectDetailsAndRelationships() {
        CapstoneProject project = new CapstoneProject();
        project.setId(1L);
        project.setTitle("Test Project");
        project.setDescription("Project description");

        assertThat(project.toString()).contains("CapstoneProject");
        assertThat(project.toString()).contains("id=1");
        assertThat(project.toString()).contains("title=Test Project");
        assertThat(project.toString()).contains("description=Project description");
        assertThat(project.toString()).contains("allowedPrograms=[]");
        assertThat(project.toString()).contains("maxStudents=5");
        assertThat(project.toString()).contains("students=[]");
        assertThat(project.toString()).contains("appliedStudents=[]");
        assertThat(project.toString()).contains("professor=null");
    }

    @Test
    void addsAndRemovesRestrictions() {
        Program firstRestriction = Program.SOFT_ENG;
        Program secondRestriction = Program.COMPSYS_ENG;
        CapstoneProject project = new CapstoneProject();

        project.addAllowedPrograms(Set.of(firstRestriction, secondRestriction));
        project.removeAllowedPrograms(Set.of(firstRestriction));

        assertThat(project.getAllowedPrograms()).containsExactly(secondRestriction);
    }

    @Test
    void addsAndRemovesStudents() {
        Student firstStudent = new Student();
        Student secondStudent = new Student();
        CapstoneProject project = new CapstoneProject();
        project.setStudents(new HashSet<>());

        project.addStudent(firstStudent);
        project.addStudent(secondStudent);
        project.removeStudent(firstStudent);

        assertThat(project.getStudents()).containsExactly(secondStudent);
    }

    @Test
    void testMaxStudents() {
        CapstoneProject project = new CapstoneProject();
        assertThat(project.getMaxStudents()).isEqualTo(5);

        project.setMaxStudents(10);
        assertThat(project.getMaxStudents()).isEqualTo(10);
    }
}
