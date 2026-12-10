package com.github.ztmma31.cpm.app.service;

import com.github.ztmma31.cpm.app.entities.Coordinator;
import com.github.ztmma31.cpm.app.entities.ReportDeadline;
import com.github.ztmma31.cpm.app.entities.ReportDeadlineRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ReportDeadlineService {

    private final ReportDeadlineRepository deadlines;

    public ReportDeadlineService(ReportDeadlineRepository deadlines) { this.deadlines = deadlines; }

    public List<ReportDeadline> getAllDeadlines() { return deadlines.findAllByOrderByDueDateAsc(); }

    public Optional<ReportDeadline> getEarliestDeadline() {
        return deadlines.findAllByOrderByDueDateAsc().stream().findFirst();
    }

    // Creates a global deadline, or updates the existing deadline with the same report name
    @Transactional
    public ReportDeadline saveDeadline(String reportName, LocalDateTime dueDate, Coordinator coordinator) {
        String normalizedName = reportName == null ? "" : reportName.trim();
        if (normalizedName.isBlank()) {
            throw new IllegalArgumentException("Report name is required.");
        }
        if (dueDate == null) {
            throw new IllegalArgumentException("A submission deadline is required.");
        }

        ReportDeadline deadline = deadlines.findByReportNameIgnoreCase(normalizedName).
            orElseGet(ReportDeadline::new);
        deadline.setReportName(normalizedName);
        deadline.setDueDate(dueDate);
        deadline.setCreatedBy(coordinator);
        return deadlines.save(deadline);
    }
}
