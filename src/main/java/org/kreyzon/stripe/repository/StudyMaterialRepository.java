package org.kreyzon.stripe.repository;

import org.kreyzon.stripe.entity.StudyMaterial;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StudyMaterialRepository extends JpaRepository<StudyMaterial, Long> {
    List<StudyMaterial> findByModuleContentId(Long moduleContentId);
}
