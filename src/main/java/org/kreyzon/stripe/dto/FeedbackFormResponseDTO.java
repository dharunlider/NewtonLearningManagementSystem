package org.kreyzon.stripe.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.kreyzon.stripe.enums.FeedbackType;

import java.util.List;

@Data
@AllArgsConstructor
public class FeedbackFormResponseDTO {
    private Long id;
    private String title;
    private String moduleName;
    private FeedbackType feedbackType;
    private List<FeedbackQuestionDTO> questions;
}