package org.kreyzon.stripe.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

// dto/MeetingAttendanceDTO.java
@Getter
@Setter
public class MeetingAttendanceDTO {
    private String sessionId;
    private String meetingId;
    private String intakeId;
    private Long batchId;
    private List<ParticipantRecord> participants;

    @Getter
    @Setter
    public static class ParticipantRecord {
        private Long studentId;
        private String studentName;
        private String joinedAt;   // ISO string from Dyte
        private String leftAt;
        private Double durationSeconds;
        private boolean present;
    }
}