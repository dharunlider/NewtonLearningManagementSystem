package org.kreyzon.stripe.repository;

import org.kreyzon.stripe.entity.FeedbackStudent;
import org.kreyzon.stripe.entity.StudentFeedback;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StudentFeedbackRepository extends JpaRepository<StudentFeedback, Long> {

    boolean existsByStudentIdAndFeedbackForm_Id(Long studentId, Long formId);

    List<StudentFeedback> findByFeedbackForm_Id(Long formId);

    boolean existsByFeedbackForm_Id(Long formId);
}
