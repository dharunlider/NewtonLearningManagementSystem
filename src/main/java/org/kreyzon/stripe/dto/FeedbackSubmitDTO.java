package org.kreyzon.stripe.dto;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Map;

@Getter
@Data
public class FeedbackSubmitDTO {
    private Long studentId;
    private Long formId;
    private List<AnswerDTO> answers;
}
