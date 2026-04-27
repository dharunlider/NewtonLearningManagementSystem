
package org.kreyzon.stripe.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.kreyzon.stripe.enums.FeedbackType;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EligibleFormDTO {
    private Long id;
    private String title;
    private FeedbackType feedbackType;
    private Long batchId;
    private String intakeId;
    private Integer moduleNumber;
    private String moduleName;
    private List<FeedbackQuestionDTO> questions;  // reuse existing DTO
    private boolean completed;   // true if this student already submitted
}