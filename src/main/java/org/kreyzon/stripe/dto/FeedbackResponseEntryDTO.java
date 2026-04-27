package org.kreyzon.stripe.dto;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import org.kreyzon.stripe.enums.FeedbackType;

import java.time.LocalDateTime;
import java.util.Map;

@Data
public class FeedbackResponseEntryDTO {
    private Long studentFeedbackId;
    private Long studentId;
    private String studentName;
    private Long batchId;
    private String intakeId;
    private Integer moduleNumber;
    private FeedbackType feedbackType;
    private LocalDateTime submittedAt;
    private Map<Long, String> answers; // questionId -> answer value
}
