package org.kreyzon.stripe.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class QuestionResponseDTO {
    private Long id;
    private Long trentAssessmentId;
    private String questionText;
    private String questionType;
    private Integer marks;
    private Integer orderIndex;
    private String modelAnswer;

    // For MCQ and TRUE_FALSE
    private List<QuestionOptionDTO> options;

    // For MATCH - the correct pairings (only returned to admin/teacher views)
    private List<MatchPairDTO> matchPairs;

    // NEW: For MATCH - right-side items shuffled randomly for student quiz view
    // Frontend uses this list to populate dropdown options so order is never predictable
    private List<String> shuffledRightItems;
}