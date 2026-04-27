package org.kreyzon.stripe.controller;

import org.kreyzon.stripe.dto.QuizResultDTO;
import org.kreyzon.stripe.dto.QuizSubmissionRequestDTO;
import org.kreyzon.stripe.entity.StudentAnswer;
import org.kreyzon.stripe.repository.StudentAnswerRepository;
import org.kreyzon.stripe.service.StudentQuizService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/quiz")
public class StudentQuizController {

    @Autowired
    private StudentQuizService quizService;

    @Autowired
    private StudentAnswerRepository studentAnswerRepository;

    @PostMapping("/submit")
    public ResponseEntity<QuizResultDTO> submitQuiz(
            @RequestBody QuizSubmissionRequestDTO request) {
        return ResponseEntity.ok(quizService.submitQuiz(request));
    }

    @GetMapping("/results/{studentId}/{assessmentId}")
    public ResponseEntity<List<StudentAnswer>> getStudentResults(
            @PathVariable Long studentId,
            @PathVariable Long assessmentId) {
        return ResponseEntity.ok(
                quizService.getStudentResults(studentId, assessmentId));
    }

    @GetMapping("/results/assessment/{assessmentId}")
    public ResponseEntity<List<StudentAnswer>> getAllResults(
            @PathVariable Long assessmentId) {
        return ResponseEntity.ok(
                quizService.getAllResultsForAssessment(assessmentId));
    }

//    @GetMapping("/student/{studentId}")
//    public ResponseEntity<List<StudentAnswer>> getByStudent(@PathVariable Long studentId) {
//        return ResponseEntity.ok(studentAnswerRepository.findByStudentId(studentId));
//    }

//    // Get answers for a specific student + assessment (for review)
//    @GetMapping("/results/{studentId}/{assessmentId}")
//    public ResponseEntity<List<StudentAnswer>> getStudentAssessmentAnswers(
//            @PathVariable Long studentId,
//            @PathVariable Long assessmentId) {
//        return ResponseEntity.ok(
//                studentAnswerRepository.findByStudentIdAndTrentAssessmentId(studentId, assessmentId)
//        );
//    }

    // Get all answers by intake (for teacher)
    @GetMapping("/results/intake/{intakeId}")
    public ResponseEntity<List<StudentAnswer>> getByIntake(
            @PathVariable String intakeId) {
        return ResponseEntity.ok(studentAnswerRepository.findByIntakeId(intakeId));
    }

    // Get all answers by studentId (to check which quizzes submitted)
    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<StudentAnswer>> getByStudent(
            @PathVariable Long studentId) {
        return ResponseEntity.ok(studentAnswerRepository.findByStudentId(studentId));
    }

}