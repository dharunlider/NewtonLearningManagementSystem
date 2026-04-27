package org.kreyzon.stripe.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TrentAssessmentRequestDTO {
    private Long batchId;
    private String moduleName;
    private Long moduleId;          // NEW: must be sent from frontend when creating/updating
    private String description;
    private String url;           // only for FILE
    private String assessmentType; // "FILE" or "QUIZ"
}
