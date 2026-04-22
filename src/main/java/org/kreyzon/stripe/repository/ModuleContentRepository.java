package org.kreyzon.stripe.repository;

import org.kreyzon.stripe.entity.ModuleContent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ModuleContentRepository extends JpaRepository<ModuleContent, Long> {
    List<ModuleContent> findByBatchId(Long batchId);
}
