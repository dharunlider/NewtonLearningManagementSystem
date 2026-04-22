package org.kreyzon.stripe.repository;

import org.kreyzon.stripe.entity.UploadCurriculum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface UploadCurriculumRepository extends JpaRepository<UploadCurriculum, Long> {
    @Query("SELECT u FROM UploadCurriculum u WHERE u.curriculum_id = :curriculumId")
    List<UploadCurriculum> findByCurriculumId(@Param("curriculumId") Long curriculumId);
}

