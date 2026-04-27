package org.kreyzon.stripe.repository;

import org.kreyzon.stripe.entity.AssessmentQuestion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AssessmentQuestionRepository extends JpaRepository<AssessmentQuestion, Long> {
    List<AssessmentQuestion> findByTrentAssessmentIdOrderByOrderIndex(Long trentAssessmentId);
    void deleteByTrentAssessmentId(Long trentAssessmentId);
}