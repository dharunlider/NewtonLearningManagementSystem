//package org.kreyzon.stripe.repository;
//
//import org.kreyzon.stripe.entity.StudentAnswer;
//import org.springframework.data.jpa.repository.JpaRepository;
//import java.util.List;
//
//public interface StudentAnswerRepository extends JpaRepository<StudentAnswer, Long> {
//    List<StudentAnswer> findByStudentIdAndTrentAssessmentId(Long studentId, Long trentAssessmentId);
//    List<StudentAnswer> findByTrentAssessmentId(Long trentAssessmentId);
//    boolean existsByStudentIdAndTrentAssessmentId(Long studentId, Long trentAssessmentId);
//    List<StudentAnswer> findByStudentId(Long studentId);
//
//    List<StudentAnswer> findByIntakeId(String intakeId);
//
//    // StudentAnswerRepository.java — add:
//    long countByTrentAssessmentId(Long trentAssessmentId);
//
//    // Check if student already submitted
//}

package org.kreyzon.stripe.repository;

import org.kreyzon.stripe.entity.StudentAnswer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface StudentAnswerRepository extends JpaRepository<StudentAnswer, Long> {

    boolean existsByStudentIdAndTrentAssessmentId(Long studentId, Long trentAssessmentId);

    List<StudentAnswer> findByStudentIdAndTrentAssessmentId(Long studentId, Long trentAssessmentId);

    List<StudentAnswer> findByTrentAssessmentId(Long trentAssessmentId);

    List<StudentAnswer> findByStudentId(Long studentId);

    List<StudentAnswer> findByIntakeId(String intakeId);

    // NEW: delete all answers for a specific question (called when question or assessment is deleted)
    @Modifying
    @Transactional
    @Query("DELETE FROM StudentAnswer sa WHERE sa.questionId = :questionId")
    void deleteByQuestionId(Long questionId);

    // NEW: delete all answers for an entire assessment (called when assessment is deleted)
    @Modifying
    @Transactional
    @Query("DELETE FROM StudentAnswer sa WHERE sa.trentAssessmentId = :trentAssessmentId")
    void deleteByTrentAssessmentId(Long trentAssessmentId);
}