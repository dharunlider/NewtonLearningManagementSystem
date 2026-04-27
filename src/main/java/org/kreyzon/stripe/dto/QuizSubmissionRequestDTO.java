package org.kreyzon.stripe.dto;

import lombok.Getter;
import lombok.Setter;
import java.util.List;

@Getter
@Setter
public class QuizSubmissionRequestDTO {
    private Long studentId;
    private Long trentAssessmentId;
    private Long batchId;
    private String intakeId;
    private List<AnswerItemDTO> answers;
}