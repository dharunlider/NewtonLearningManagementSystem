package org.kreyzon.stripe.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Map;

@Getter
@Setter
public class FeedbackSubmitDTO {
    private Long studentId;
    private List<AnswerDTO> answers;
}
