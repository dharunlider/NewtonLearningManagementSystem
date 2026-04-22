package org.kreyzon.stripe.entity;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
public class StudentSubmission {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long studentId;
    private Long trentAssessmentId;
    private String url;
    private LocalDateTime submittedAt = LocalDateTime.now();
    private Long batchId;
    private String intakeId;
    private String moduleName;
    private Long grade;
    private String comments;
    private String approver;
    private LocalDateTime approvedAt;
}
