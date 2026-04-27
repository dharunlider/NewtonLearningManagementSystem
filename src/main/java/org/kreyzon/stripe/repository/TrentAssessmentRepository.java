package org.kreyzon.stripe.repository;


import org.kreyzon.stripe.entity.TrentAssessment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TrentAssessmentRepository extends JpaRepository<TrentAssessment, Long> {
    List<TrentAssessment> findByBatchId(Long batchId);
    List<TrentAssessment> findByBatchIdAndModuleName(Long batchId, String moduleName);
    List<TrentAssessment> findByBatchIdAndModuleId(Long batchId, Long moduleId);

}
