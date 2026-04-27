package org.kreyzon.stripe.repository;

import org.kreyzon.stripe.entity.FeedbackForm;
import org.kreyzon.stripe.enums.FeedbackType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FeedbackFormRepository extends JpaRepository<FeedbackForm, Long> {
    Optional<FeedbackForm> findByBatchIdAndModuleNumber(Long batchId, Integer moduleNumber);
    Optional<FeedbackForm> findByFeedbackType(FeedbackType type);


    List<FeedbackForm> findByActiveTrue();
}
