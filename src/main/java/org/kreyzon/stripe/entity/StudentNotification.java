package org.kreyzon.stripe.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class StudentNotification {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long grade;
    private Long batchId;
    private Long studentSubmissionId;
    private String comments;
    private String approver;
    private boolean seen;
    private Long studentId;
    private String intakeId;
    private String moduleName;
    private LocalDateTime approvedAt;
}
