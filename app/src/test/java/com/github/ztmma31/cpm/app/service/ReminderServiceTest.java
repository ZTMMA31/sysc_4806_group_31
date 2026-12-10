package com.github.ztmma31.cpm.app.service;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.github.ztmma31.cpm.app.entities.CapstoneProject;
import com.github.ztmma31.cpm.app.entities.Reminder;
import com.github.ztmma31.cpm.app.entities.ReminderRepository;
import com.github.ztmma31.cpm.app.entities.Student;
import com.github.ztmma31.cpm.app.entities.StudentRepository;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import org.junit.jupiter.api.Test;

public class ReminderServiceTest {

    private final StudentRepository students = mock(StudentRepository.class);
    private final ReminderRepository reminders = mock(ReminderRepository.class);
    private final ReminderService service = new ReminderService(students, reminders);

    private static Student student(String username) {
        Student s = new Student();
        s.setUsername(username);
        return s;
    }

    @Test
    void blankOrMissingQueryListsAllStudentsWithoutProjects() {
        Student s = student("Max");
        when(students.findByProjectIsNull()).thenReturn(List.of(s));

        assertThat(service.findStudentsWithoutProject(null)).containsExactly(s);
        assertThat(service.findStudentsWithoutProject("    ")).containsExactly(s);
    }

    @Test
    void queryFiltersByUsernameAfterTrimming() {
        Student s = student("Edward");
        when(students.findByProjectIsNullAndUsernameContainingIgnoreCase("Edward")).thenReturn(List.of(s));

        assertThat(service.findStudentsWithoutProject("  Edward  ")).containsExactly(s);
    }

    @Test
    void sendReminderSavesDefaultMessageForStudentWithoutProject() {
        Student s = student("Zane");
        when(students.findById(1L)).thenReturn(Optional.of(s));
        when(reminders.save(any(Reminder.class))).thenAnswer(inv -> inv.getArgument(0));

        Reminder sent = service.sendReminder(1);

        assertThat(sent.getStudent()).isSameInstanceAs(s);
        assertThat(sent.getMessage()).isEqualTo(ReminderService.DEFAULT_MESSAGE);
        assertThat(sent.getSentAt()).isNotNull();
    }
}
