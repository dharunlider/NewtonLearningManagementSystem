package org.kreyzon.stripe.repository;

import org.kreyzon.stripe.entity.MatchPair;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MatchPairRepository extends JpaRepository<MatchPair, Long> {
    List<MatchPair> findByQuestionId(Long questionId);
    void deleteByQuestionId(Long questionId);
}