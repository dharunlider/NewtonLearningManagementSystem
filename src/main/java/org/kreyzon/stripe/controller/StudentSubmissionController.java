package org.kreyzon.stripe.controller;

import org.kreyzon.stripe.dto.StudentSubmissionRequestDTO;
import org.kreyzon.stripe.entity.StudentSubmission;
import org.kreyzon.stripe.repository.StudentAnswerRepository;
import org.kreyzon.stripe.repository.StudentSubmissionRepository;
import org.kreyzon.stripe.service.StudentSubmissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/submissions")
public class StudentSubmissionController {
    @Autowired
    private StudentSubmissionRepository repository;

    @Autowired
    private StudentSubmissionService submissionService;

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private StudentAnswerRepository studentAnswerRepository;

    @PostMapping("/upload")
    public ResponseEntity<String> uploadSubmission(@RequestBody StudentSubmissionRequestDTO request) {
        return ResponseEntity.ok(submissionService.uploadSubmission(request));
    }

    @GetMapping("/{trentAssessmentId}")
    public ResponseEntity<List<StudentSubmission>> getSubmissions(@PathVariable Long trentAssessmentId) {
        return ResponseEntity.ok(submissionService.getSubmissionsByAssessmentId(trentAssessmentId));
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<StudentSubmission>> getSubmissionsByStudentId(@PathVariable Long studentId) {
        return ResponseEntity.ok(submissionService.getSubmissionsByStudentId(studentId));
    }

    @GetMapping("/batch/{batchId}")
    public ResponseEntity<List<StudentSubmission>> getSubmissionsByBatch(@PathVariable Long batchId) {
        return ResponseEntity.ok(submissionService.getSubmissionsByBatch(batchId));
    }

    @GetMapping("/intake/{intakeId}")
    public ResponseEntity<List<StudentSubmission>> getSubmissionsByIntake(@PathVariable String intakeId) {
        return ResponseEntity.ok(submissionService.getSubmissionsByIntake(intakeId));
    }

    @GetMapping("/batch/{batchId}/intake/{intakeId}")
    public ResponseEntity<List<StudentSubmission>> getSubmissionsByBatchAndIntake(
            @PathVariable Long batchId, @PathVariable String intakeId) {
        return ResponseEntity.ok(submissionService.getSubmissionsByBatchAndIntake(batchId, intakeId));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<String> updateSubmissionProgress(
            @PathVariable Long id,
            @RequestBody StudentSubmissionRequestDTO request) {
        String response = submissionService.updateSubmissionProgress(id, request);
        if (response.equals("Submission not found.")) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deleteSubmission(@PathVariable Long id) {
        String response = submissionService.deleteSubmission(id);
        if (response.equals("Submission not found.")) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/delete/assessment/{trentAssessmentId}")
    public ResponseEntity<String> deleteSubmissionsByAssessmentId(@PathVariable Long trentAssessmentId) {
        String response = submissionService.deleteSubmissionsByAssessmentId(trentAssessmentId);
        if (response.equals("No submissions found for the given assessment ID.")) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(response);
    }

    // StudentSubmissionController.java — add this endpoint
    @GetMapping("/count/assessment/{trentAssessmentId}")
    public ResponseEntity<Map<String, Long>> getSubmissionCountByAssessmentId(
            @PathVariable Long trentAssessmentId) {
        long count = submissionService.countByAssessmentId(trentAssessmentId);
        return ResponseEntity.ok(Map.of("count", count));
    }

}
