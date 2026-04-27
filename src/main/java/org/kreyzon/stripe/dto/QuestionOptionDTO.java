package org.kreyzon.stripe.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class QuestionOptionDTO {
    private String optionText;
    private Boolean isCorrect;
}