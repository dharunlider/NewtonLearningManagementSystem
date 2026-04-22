package org.kreyzon.stripe.repository;

import org.kreyzon.stripe.entity.Curriculum;
import org.kreyzon.stripe.entity.UploadCurriculum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CurriculumRepository extends JpaRepository<Curriculum, Long> {


}
