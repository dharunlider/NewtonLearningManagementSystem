package org.kreyzon.stripe.repository;

import org.kreyzon.stripe.entity.FeedbackAnswer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FeedbackAnswerRepository extends JpaRepository<FeedbackAnswer, Long> {
    List<FeedbackAnswer> findByStudentFeedbackId(Long studentFeedbackId);


    void deleteByStudentFeedbackId(Long studentFeedbackId);
}
