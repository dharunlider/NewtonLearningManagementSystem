package org.kreyzon.stripe.controller;

import org.kreyzon.stripe.dto.TrentAssessmentRequestDTO;
import org.kreyzon.stripe.entity.TrentAssessment;
import org.kreyzon.stripe.repository.TrentAssessmentRepository;
import org.kreyzon.stripe.service.StudentSubmissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/trent_assessments")
public class TrentAssessmentController {
    @Autowired
    private TrentAssessmentRepository repository;

    @Autowired
    private StudentSubmissionService studentSubmissionService;

    @PostMapping("/upload")
    public ResponseEntity<String> uploadAssessment(@RequestBody TrentAssessmentRequestDTO request) {
        TrentAssessment assessment = new TrentAssessment();
        assessment.setBatchId(request.getBatchId());
        assessment.setModuleName(request.getModuleName());
        assessment.setDescription(request.getDescription());
        assessment.setUrl(request.getUrl()); // Use the provided file URL
        repository.save(assessment);
        return ResponseEntity.ok("Assessment uploaded: " + request.getUrl());
    }

    @GetMapping("/{batchId}")
    public ResponseEntity<List<TrentAssessment>> getAssessments(@PathVariable Long batchId) {
        return ResponseEntity.ok(repository.findByBatchId(batchId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TrentAssessment> updateAssessment(@PathVariable Long id, @RequestBody TrentAssessmentRequestDTO request) {
        Optional<TrentAssessment> optionalAssessment = repository.findById(id);

        if (optionalAssessment.isPresent()) {
            TrentAssessment assessment = optionalAssessment.get();
            assessment.setBatchId(request.getBatchId());
            assessment.setModuleName(request.getModuleName());
            assessment.setDescription(request.getDescription());
            assessment.setUrl(request.getUrl());
            TrentAssessment updatedAssessment = repository.save(assessment);
            return ResponseEntity.ok(updatedAssessment);
        } else {
            return ResponseEntity.notFound().build();
        }
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteAssessment(@PathVariable Long id) {
        if (repository.existsById(id)) {
            repository.deleteById(id);
            // Delete associated student submissions first
            studentSubmissionService.deleteSubmissionsByAssessmentId(id);
            return ResponseEntity.ok("Assessment deleted successfully.");
        } else {
            return ResponseEntity.notFound().build();
        }
    }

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

}