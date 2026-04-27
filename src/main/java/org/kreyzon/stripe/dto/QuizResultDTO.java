package org.kreyzon.stripe.dto;

import lombok.Getter;
import lombok.Setter;
import java.util.List;

@Getter
@Setter
public class QuizResultDTO {
    private Long studentId;
    private Long trentAssessmentId;
    private Long totalMarks;
    private Long earnedMarks;
    private Double percentage;
    private List<AnswerResultDTO> answerResults;

    @Getter
    @Setter
    public static class AnswerResultDTO {
        private Long questionId;
        private String yourAnswer;
        private Boolean isCorrect;
        private Long marksAwarded;
    }
}