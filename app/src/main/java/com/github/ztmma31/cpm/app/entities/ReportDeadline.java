package com.github.ztmma31.cpm.app.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;

@Getter
@Setter
@ToString
@Entity
public class ReportDeadline {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // The report name identifies the global report type
    @Column(nullable = false, unique = true, length = 120)
    private String reportName;

    @Column(nullable = false)
    private LocalDateTime dueDate;

    @ManyToOne(optional = false)
    @ToString.Exclude
    private Coordinator createdBy;
}
