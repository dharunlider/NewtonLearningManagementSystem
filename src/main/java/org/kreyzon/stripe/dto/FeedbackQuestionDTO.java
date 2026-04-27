package org.kreyzon.stripe.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import org.kreyzon.stripe.enums.QuestionType;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class FeedbackQuestionDTO {
    private Long id;
    private String questionText;
    private QuestionType questionType;
    private int orderIndex;
    private List<String> mcqOptions;
    private boolean required;
}