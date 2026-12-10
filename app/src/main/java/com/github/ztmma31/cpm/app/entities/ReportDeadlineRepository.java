package com.github.ztmma31.cpm.app.entities;

import org.springframework.data.repository.ListCrudRepository;

import java.util.List;
import java.util.Optional;

public interface ReportDeadlineRepository extends ListCrudRepository<ReportDeadline, Long> {

    Optional<ReportDeadline> findByReportNameIgnoreCase(String reportName);

    List<ReportDeadline> findAllByOrderByDueDateAsc();
}
