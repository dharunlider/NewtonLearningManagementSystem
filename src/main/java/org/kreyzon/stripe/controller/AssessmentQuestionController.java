//package org.kreyzon.stripe.controller;
//
//import org.kreyzon.stripe.dto.QuestionRequestDTO;
//import org.kreyzon.stripe.dto.QuestionResponseDTO;
//import org.kreyzon.stripe.service.AssessmentQuestionService;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.List;
//
//@RestController
//@RequestMapping("/assessment_questions")
//public class AssessmentQuestionController {
//
//    @Autowired
//    private AssessmentQuestionService questionService;
//
//    @PostMapping("/add")
//    public ResponseEntity<QuestionResponseDTO> addQuestion(
//            @RequestBody QuestionRequestDTO dto) {
//        return ResponseEntity.ok(questionService.addQuestion(dto));
//    }
//
//    @GetMapping("/{trentAssessmentId}")
//    public ResponseEntity<List<QuestionResponseDTO>> getQuestions(
//            @PathVariable Long trentAssessmentId) {
//        return ResponseEntity.ok(
//                questionService.getQuestionsByAssessment(trentAssessmentId));
//    }
//
//    @PutMapping("/{id}")
//    public ResponseEntity<QuestionResponseDTO> updateQuestion(
//            @PathVariable Long id, @RequestBody QuestionRequestDTO dto) {
//        return ResponseEntity.ok(questionService.updateQuestion(id, dto));
//    }
//
//    @DeleteMapping("/{id}")
//    public ResponseEntity<String> deleteQuestion(@PathVariable Long id) {
//        questionService.deleteQuestion(id);
//        return ResponseEntity.ok("Question deleted successfully.");
//    }
//}

package org.kreyzon.stripe.controller;

import org.kreyzon.stripe.dto.QuestionRequestDTO;
import org.kreyzon.stripe.dto.QuestionResponseDTO;
import org.kreyzon.stripe.service.AssessmentQuestionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/assessment_questions")
public class AssessmentQuestionController {

    @Autowired
    private AssessmentQuestionService questionService;

    // Admin/teacher view — returns matchPairs with correct order, no shuffle
    @PostMapping("/add")
    public ResponseEntity<QuestionResponseDTO> addQuestion(@RequestBody QuestionRequestDTO dto) {
        return ResponseEntity.ok(questionService.addQuestion(dto));
    }

    // Admin/teacher view — correct pairs shown in order
    @GetMapping("/{trentAssessmentId}")
    public ResponseEntity<List<QuestionResponseDTO>> getQuestions(
            @PathVariable Long trentAssessmentId) {
        return ResponseEntity.ok(questionService.getQuestionsByAssessment(trentAssessmentId));
    }

    // NEW: Student view — MATCH right-side items are shuffled
    // Frontend student quiz page should call THIS endpoint instead of the one above
    @GetMapping("/student/{trentAssessmentId}")
    public ResponseEntity<List<QuestionResponseDTO>> getQuestionsForStudent(
            @PathVariable Long trentAssessmentId) {
        return ResponseEntity.ok(questionService.getQuestionsForStudent(trentAssessmentId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<QuestionResponseDTO> updateQuestion(
            @PathVariable Long id, @RequestBody QuestionRequestDTO dto) {
        return ResponseEntity.ok(questionService.updateQuestion(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteQuestion(@PathVariable Long id) {
        questionService.deleteQuestion(id);
        return ResponseEntity.ok("Question deleted successfully.");
    }
}