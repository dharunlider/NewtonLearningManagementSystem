package org.kreyzon.stripe.dto;

import lombok.Getter;
import lombok.Setter;
import java.util.List;

@Getter
@Setter
public class QuestionRequestDTO {
    private Long trentAssessmentId;
    private String questionText;
    private String questionType;   // "MCQ", "TRUE_FALSE", "MATCH", "SHORT_ANSWER"
    private Integer marks;
    private Integer orderIndex;
    // QuestionRequestDTO.java — add field:
    private String modelAnswer;

    // For MCQ and TRUE_FALSE
    private List<QuestionOptionDTO> options;

    // For MATCH
    private List<MatchPairDTO> matchPairs;
}