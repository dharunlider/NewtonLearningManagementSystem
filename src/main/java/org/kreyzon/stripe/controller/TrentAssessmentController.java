package org.kreyzon.stripe.controller;

import org.kreyzon.stripe.dto.TrentAssessmentRequestDTO;
import org.kreyzon.stripe.entity.TrentAssessment;
import org.kreyzon.stripe.enums.AssessmentType;
import org.kreyzon.stripe.repository.TrentAssessmentRepository;
import org.kreyzon.stripe.service.AssessmentQuestionService;
import org.kreyzon.stripe.service.StudentSubmissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/trent_assessments")
public class TrentAssessmentController {

    @Autowired
    private TrentAssessmentRepository repository;

    @Autowired
    private StudentSubmissionService studentSubmissionService;

    @Autowired
    private AssessmentQuestionService assessmentQuestionService;

    // ── GET all assessments for a batch ──────────────────────────────────────
    @GetMapping("/{batchId}")
    public ResponseEntity<List<TrentAssessment>> getAssessments(@PathVariable Long batchId) {
        return ResponseEntity.ok(repository.findByBatchId(batchId));
    }

    // ── GET by batchId + moduleName (legacy, keep for backward compat) ────────
    @GetMapping("/{batchId}/{moduleName}")
    public ResponseEntity<List<TrentAssessment>> getAssessmentsByModuleName(
            @PathVariable Long batchId,
            @PathVariable String moduleName) {
        List<TrentAssessment> assessments = repository.findByBatchIdAndModuleName(batchId, moduleName);
        if (assessments.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(assessments);
    }

    // ── GET by batchId + moduleId (NEW — preferred, immune to name changes) ──
    @GetMapping("/batch/{batchId}/module/{moduleId}")
    public ResponseEntity<List<TrentAssessment>> getAssessmentsByModuleId(
            @PathVariable Long batchId,
            @PathVariable Long moduleId) {
        List<TrentAssessment> assessments = repository.findByBatchIdAndModuleId(batchId, moduleId);
        return ResponseEntity.ok(assessments);
    }

    // ── CREATE assessment (returns full entity with generated id) ─────────────
    @PostMapping("/upload")
    public ResponseEntity<TrentAssessment> uploadAssessment(
            @RequestBody TrentAssessmentRequestDTO request) {
        TrentAssessment assessment = new TrentAssessment();
        assessment.setBatchId(request.getBatchId());
        assessment.setModuleName(request.getModuleName());
        assessment.setModuleId(request.getModuleId());          // NEW
        assessment.setDescription(request.getDescription());
        assessment.setUrl(request.getUrl());
        assessment.setAssessmentType(
                request.getAssessmentType() != null
                        ? AssessmentType.valueOf(request.getAssessmentType())
                        : AssessmentType.FILE
        );
        TrentAssessment saved = repository.save(assessment);
        return ResponseEntity.ok(saved);
    }

    // ── UPDATE assessment ─────────────────────────────────────────────────────
    @PutMapping("/{id}")
    public ResponseEntity<TrentAssessment> updateAssessment(
            @PathVariable Long id,
            @RequestBody TrentAssessmentRequestDTO request) {
        Optional<TrentAssessment> optionalAssessment = repository.findById(id);
        if (optionalAssessment.isPresent()) {
            TrentAssessment assessment = optionalAssessment.get();
            assessment.setBatchId(request.getBatchId());
            assessment.setModuleName(request.getModuleName());
            assessment.setModuleId(request.getModuleId());      // NEW
            assessment.setDescription(request.getDescription());
            assessment.setUrl(request.getUrl());
            TrentAssessment updatedAssessment = repository.save(assessment);
            return ResponseEntity.ok(updatedAssessment);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // ── DELETE assessment (with cascade to submissions + quiz answers) ────────
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteAssessment(@PathVariable Long id) {
        if (repository.existsById(id)) {
            // Delete file submissions
            studentSubmissionService.deleteSubmissionsByAssessmentId(id);
            // Delete quiz questions (options + match pairs + answers)
            assessmentQuestionService.deleteQuestionsByAssessmentId(id);
            repository.deleteById(id);
            return ResponseEntity.ok("Assessment deleted successfully.");
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // ── Count submissions (used by admin to block delete) ────────────────────
    @GetMapping("/submissions/count/{assessmentId}")
    public ResponseEntity<Map<String, Long>> getSubmissionCountForAssessment(
            @PathVariable Long assessmentId) {
        long fileCount = studentSubmissionService.countByAssessmentId(assessmentId);
        return ResponseEntity.ok(Map.of("count", fileCount));
    }

}