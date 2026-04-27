package org.kreyzon.stripe.controller;
import lombok.RequiredArgsConstructor;
import org.kreyzon.stripe.dto.*;

import org.kreyzon.stripe.entity.StudentFeedback;
import org.kreyzon.stripe.enums.FeedbackType;
import org.kreyzon.stripe.message.ApiResponse;
import org.kreyzon.stripe.repository.FeedbackFormRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.kreyzon.stripe.service.FeedbackService;
import java.util.List;
import java.util.Map;


@RestController
@RequestMapping("/api/feedback")
public class FeedbackController {

    private final FeedbackService service;
    private final FeedbackFormRepository feedbackFormRepository;

    public FeedbackController(FeedbackService service, FeedbackFormRepository feedbackFormRepository) {
        this.service = service;
        this.feedbackFormRepository = feedbackFormRepository;
    }

    // CREATE FORM
//    @PostMapping("/form")
//    public ResponseEntity<?> create(@RequestBody FeedbackFormDTO dto) {
//        return ResponseEntity.ok(service.createForm(dto));
//    }

    @PostMapping("/form")
    public ResponseEntity<ApiResponse<Void>> create(@RequestBody FeedbackFormDTO dto) {
        service.createForm(dto);

        return ResponseEntity.ok(
                ApiResponse.of("Feedback form created successfully", 200)
        );
    }

    @GetMapping("/forms")
    public ResponseEntity<List<FeedbackFormResponseDTO>> getAllForms() {
        return ResponseEntity.ok(service.getAllFormsWithQuestions());
    }

    // GET FORM BY ID
    @GetMapping("/form/{id}")
    public ResponseEntity<?> get(@PathVariable Long id) {
        return ResponseEntity.ok(service.getForm(id));
    }

    // GET BY MODULE
    @GetMapping("/form/module")
    public ResponseEntity<?> getByModule(@RequestParam Long batchId,
                                         @RequestParam Integer module) {
        return ResponseEntity.ok(service.getByModule(batchId, module));
    }

    // GET BY TYPE
    @GetMapping("/form/type")
    public ResponseEntity<?> getByType(@RequestParam FeedbackType type) {
        return ResponseEntity.ok(service.getByType(type));
    }

    // SUBMIT
    @PostMapping("/submit")
    public ResponseEntity<?> submit(@RequestBody FeedbackSubmitDTO dto) {
        service.submit(dto);
        return ResponseEntity.ok("Submitted");
    }

    // GET RESPONSES
//    @GetMapping("/responses/{formId}")
//    public ResponseEntity<?> getResponses(@PathVariable Long formId) {
//        return ResponseEntity.ok(service.getResponses(formId));
//    }

    @GetMapping("/responses/{formId}")
    public ResponseEntity<FeedbackResponseDTO> getResponses(@PathVariable Long formId) {
        return ResponseEntity.ok(service.getFormattedResponses(formId));
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.ok("Deleted");
    }

    @GetMapping("/eligible")
    public ResponseEntity<List<EligibleFormDTO>> getEligibleForms(
            @RequestParam(required = false) Long batchId,
            @RequestParam(required = false) String intakeId,
            @RequestParam(required = false) Long studentId) {
        return ResponseEntity.ok(service.getEligibleForms(batchId, intakeId, studentId));
    }// EDIT FORM
    @PutMapping("/form/update/{id}")
    public ResponseEntity<ApiResponse<Void>> updateForm(
            @PathVariable Long id,
            @RequestBody FeedbackFormDTO dto) {
        service.updateForm(id, dto);
        return ResponseEntity.ok(ApiResponse.of("Feedback form updated successfully", 200));
    }

    // DELETE FORM (with submission guard)
    @DeleteMapping("/form/delete/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteForm(@PathVariable Long id) {
        service.deleteForm(id);
        return ResponseEntity.ok(ApiResponse.of("Feedback form deleted successfully", 200));
    }


}
