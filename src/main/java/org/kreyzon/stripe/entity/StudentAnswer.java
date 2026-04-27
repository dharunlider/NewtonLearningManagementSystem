package org.kreyzon.stripe.entity;

import lombok.Getter;
import lombok.Setter;
import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
public class StudentAnswer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long studentId;
    private Long trentAssessmentId;
    private Long questionId;
    private String answer;
    private Boolean isCorrect;
    private Long marksAwarded;
    private LocalDateTime submittedAt = LocalDateTime.now();
    private Long batchId;
    private String intakeId;
}