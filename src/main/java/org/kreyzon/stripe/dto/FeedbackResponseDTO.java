package org.kreyzon.stripe.dto;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import org.kreyzon.stripe.dto.FeedbackResponseEntryDTO;

import java.util.List;
import org.kreyzon.stripe.enums.FeedbackType;
import java.util.Map;

@Data
public class FeedbackResponseDTO {
    private FeedbackType feedbackType;
    private List<QuestionSummaryDTO> questions;
    private List<FeedbackResponseEntryDTO> responses;
}
