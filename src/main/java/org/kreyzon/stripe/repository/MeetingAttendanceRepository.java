package org.kreyzon.stripe.repository;

import org.kreyzon.stripe.entity.MeetingAttendance;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// repository/MeetingAttendanceRepository.java
public interface MeetingAttendanceRepository
        extends JpaRepository<MeetingAttendance, Long> {

    List<MeetingAttendance> findBySessionId(String sessionId);
    List<MeetingAttendance> findByBatchIdAndIntakeId(Long batchId, String intakeId);
    boolean existsBySessionId(String sessionId); // prevent duplicate saves
    List<MeetingAttendance> findByBatchId(Long batchId);
    List<MeetingAttendance> findByBatchIdAndSessionId(Long batchId, String sessionId);
}
