package org.kreyzon.stripe.dto;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Data
public class AnswerDTO {
    private Long questionId;
    private String answerText;
    private String mcqSelectedOption;
}
