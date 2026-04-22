package org.kreyzon.stripe.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
public class StudentSubmissionRequestDTO {

    private Long studentId;
    private Long trentAssessmentId;
    private String url;
    private Long batchId;
    private String intakeId;
    private String moduleName;
    private Long grade; // New field
    private String comments; // New field
    private String approver; // New field
    private LocalDateTime approvedAt; // New field

}
