package com.github.ztmma31.cpm.app.service;

import com.github.ztmma31.cpm.app.entities.Reminder;
import com.github.ztmma31.cpm.app.entities.ReminderRepository;
import com.github.ztmma31.cpm.app.entities.Student;
import com.github.ztmma31.cpm.app.entities.StudentRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class ReminderService {

    public static final String DEFAULT_MESSAGE =
        "You are not registered in a 4th year project yet. "
            + "Please browse the available projects and join one.";

    private final StudentRepository students;
    private final ReminderRepository reminders;

    public ReminderService(StudentRepository students, ReminderRepository reminders) {
        this.students = students;
        this.reminders = reminders;
    }

    // Students not registered in a project, optionally filtered by part of the username
    public List<Student> findStudentsWithoutProject(String query) {
        if (query == null || query.isBlank()) { return students.findByProjectIsNull(); }

        return students.findByProjectIsNullAndUsernameContainingIgnoreCase(query.trim());
    }

    // Sends a reminder to one student
    @Transactional
    public Reminder sendReminder(long studentId) {
        Student student = students.findById(studentId)
            .orElseThrow(() -> new NoSuchElementException("Student " + studentId + " not found"));

        if (student.getProject() != null) {
            throw new IllegalStateException(
                student.getUsername() + " is already registered in a project"
            );
        }
        return reminders.save(newReminder(student));
    }

    // Snds a reminder to every student matching the search. Returns how many were sent.
    @Transactional
    public int sendReminderToAll(String query) {
        List<Student> targets = findStudentsWithoutProject(query);
        targets.forEach(student -> reminders.save(newReminder(student)));
        return targets.size();
    }

    // A student's reminders, newest first
    public List<Reminder> getReminders(Student student) { return reminders.findByStudentOrderBySentAtDesc(student); }

    private Reminder newReminder(Student student) {
        Reminder reminder = new Reminder();
        reminder.setStudent(student);
        reminder.setMessage(DEFAULT_MESSAGE);
        reminder.setSentAt(LocalDateTime.now());
        return reminder;
    }
}

