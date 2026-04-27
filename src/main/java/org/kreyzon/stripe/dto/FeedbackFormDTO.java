package org.kreyzon.stripe.dto;

import lombok.Data;
import org.kreyzon.stripe.enums.FeedbackType;

import java.util.List;

@Data
public class FeedbackFormDTO {
    private String title;
    private FeedbackType feedbackType;
    private Long batchId;
    private String intakeId;
    private Integer moduleNumber;
    private String moduleName;
    private List<FeedbackQuestionDTO> questions;
}
