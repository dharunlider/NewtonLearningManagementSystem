package org.kreyzon.stripe.repository;

import org.kreyzon.stripe.entity.FeedbackStudent;
import org.kreyzon.stripe.entity.StudentFeedback;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StudentFeedbackRepository extends JpaRepository<StudentFeedback, Long> {

    List<StudentFeedback> findByIntakeId(String intakeId);
    List<StudentFeedback> findByBatchId(Long batchId);

    boolean existsByStudentId(Long studentId);
}
