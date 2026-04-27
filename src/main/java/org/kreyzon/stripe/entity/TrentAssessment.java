package org.kreyzon.stripe.entity;

import lombok.Getter;
import lombok.Setter;
import org.kreyzon.stripe.enums.AssessmentType;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
public class TrentAssessment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long batchId;
    private String moduleName;
    private Long moduleId;          // NEW: store module ID so name changes don't break links
    private String description;
    private String url; // only for FILE type

    @Enumerated(EnumType.STRING)
    private AssessmentType assessmentType;

    private LocalDateTime createdAt = LocalDateTime.now();
}