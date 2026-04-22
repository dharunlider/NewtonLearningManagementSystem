package org.kreyzon.stripe.dto;

import lombok.Getter;
import lombok.Setter;
import org.kreyzon.stripe.dto.FeedbackResponseEntryDTO;

import java.util.List;
import java.util.Map;

@Getter
@Setter
public class FeedbackResponseDTO {
    private Map<Long, String> questions; // questionId → questionText
    private List<FeedbackResponseEntryDTO> responses;
}
