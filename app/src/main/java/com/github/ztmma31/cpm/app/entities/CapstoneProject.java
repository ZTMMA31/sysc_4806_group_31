package com.github.ztmma31.cpm.app.entities;

import jakarta.persistence.CascadeType;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;

/* A 4th year project topic (capstone project) managed by a professor.
The professor can give a title and description and select program restrictions
for students. Students can search for and join projects that are not full.
Professors can create, delete, and archive project topics.
 */
@Getter
@Setter
@ToString
@Entity
public class CapstoneProject {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /// The title of the 4th year project. Likely only a few words.
    private String title;

    /// The description of the 4th year project topic, containing the bulk of the text.
    private String description;

    // status to check if a capstone project has been archived
    private boolean archived = false;

    // The currently submitted report
    @OneToOne(
        fetch = FetchType.LAZY, // Do not eagerly load the report file
        cascade = CascadeType.ALL, // Cascade all operations to the report file
        orphanRemoval = true // Delete the report if the project is deleted, or if a new report is submitted
    )
    private ReportFile report;

    /// Students must be in one of these programs to apply for the project.
    @ElementCollection(targetClass = Program.class)
    @Enumerated(EnumType.STRING) // Don't mess up the database if the enum order changes
    @NotEmpty
    private Set<Program> allowedPrograms = EnumSet.noneOf(Program.class);

    // Maximum number of students that can be in the project.
    @Positive
    private int maxStudents = 5;

    /// The students that are registered to this project.
    @OneToMany(mappedBy = "project")
    private Set<Student> students = new HashSet<>();

    @OneToMany(mappedBy = "appliedProject")
    private Set<Student> appliedStudents = new HashSet<>();

    /// The professor managing the project.
    @ManyToOne(optional = false)
    @JoinColumn(name = "professor_id", nullable = false)
    private Professor professor;

    public void addAllowedPrograms(Set<Program> newRestrictions)
    {
        allowedPrograms.addAll(newRestrictions);
    }

    public void removeAllowedPrograms(Set<Program> toRemove)
    {
        for (Program restriction : toRemove) {
            allowedPrograms.remove(restriction);
        }
    }

    public void addStudent(Student student)
    {
        students.add(student);
    }

    public void removeStudent(Student student)
    {
        students.remove(student);
    }

    public void toggleArchived()
    {
        archived = !archived;
    }
}
