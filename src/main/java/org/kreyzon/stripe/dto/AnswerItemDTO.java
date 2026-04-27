package org.kreyzon.stripe.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AnswerItemDTO {
    private Long questionId;
    private String answer;
    // For MATCH: JSON string like {"Java":"Language","HTML":"Markup"}
    // For MCQ/TRUE_FALSE: selected option text e.g. "True" or "Option A"
    // For SHORT_ANSWER: free text
}