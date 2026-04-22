package org.kreyzon.stripe.repository;

import org.kreyzon.stripe.entity.StudentNotification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StudentNotificationRepository extends JpaRepository<StudentNotification, Long> {
    long countBySeenFalse();
    List<StudentNotification> findBySeenFalse();
    List<StudentNotification> findByStudentId(Long studentId);
    List<StudentNotification> findByStudentIdAndSeenFalse(Long studentId);
    long countByStudentIdAndSeenFalse(Long studentId);
}
