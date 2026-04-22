package org.kreyzon.stripe.repository;

import org.kreyzon.stripe.entity.ARWritten;
import org.kreyzon.stripe.entity.PDFWritten;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PDFWrittenRepository extends JpaRepository<PDFWritten,Long> {
    PDFWritten findByStudentIdAndBatchIdAndCourseIdAndTemplateId(
            Long studentId, Long batchId, Long courseId, Long templateId);
}