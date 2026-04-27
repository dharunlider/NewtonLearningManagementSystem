package org.kreyzon.stripe.entity;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
public class MeetingAttendance {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String sessionId;
    private String meetingId;
    private String intakeId;
    private Long batchId;
    private Long studentId;
    private String studentName;
    private LocalDateTime joinedAt;
    private LocalDateTime leftAt;
    private Double durationMinutes;
    private String status; // "Present" or "Absent"
    private LocalDateTime savedAt;
}
