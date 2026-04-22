package org.kreyzon.stripe.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Map;

@Getter
@Setter
public class FeedbackResponseEntryDTO {
    private Long studentFeedbackId;
    private Long batchId;
    private String studentName;
    private LocalDateTime submittedAt;
    private Map<Long, String> answers; // questionId → answerText
}
