package org.kreyzon.stripe.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.kreyzon.stripe.enums.QuestionType;

import java.util.List;

@Data
@AllArgsConstructor
public class QuestionSummaryDTO {
    private Long questionId;
    private String questionText;
    private QuestionType questionType;
    private List<String> mcqOptions;
    private int orderIndex;
}