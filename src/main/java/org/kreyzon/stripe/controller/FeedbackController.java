package org.kreyzon.stripe.controller;
import lombok.RequiredArgsConstructor;
import org.kreyzon.stripe.dto.FeedbackResponseDTO;
import org.kreyzon.stripe.dto.FeedbackSubmitDTO;

import org.kreyzon.stripe.entity.StudentFeedback;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.kreyzon.stripe.service.FeedbackService;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/feedback")
@RequiredArgsConstructor
public class FeedbackController {

    private final FeedbackService feedbackService;

    @PostMapping("/submit")
    public ResponseEntity<String> submitFeedback(@RequestBody FeedbackSubmitDTO dto) {
        feedbackService.submitFeedback(dto);
        return ResponseEntity.ok("Feedback submitted successfully.");
    }

    @GetMapping("/intake/{intakeId}")
    public ResponseEntity<FeedbackResponseDTO> getFeedbackByIntake(@PathVariable String intakeId) {
        return ResponseEntity.ok(feedbackService.getFormattedFeedbackByIntake(intakeId));
    }

    @GetMapping("/batch/{batchId}")
    public ResponseEntity<FeedbackResponseDTO> getFeedbackByBatch(@PathVariable Long batchId) {
        return ResponseEntity.ok(feedbackService.getFormattedFeedbackByBatch(batchId));
    }


    @GetMapping("/check-submitted/{studentId}")
    public ResponseEntity<Boolean> checkFeedbackSubmitted(@PathVariable Long studentId) {
        boolean hasSubmitted = feedbackService.hasSubmittedFeedback(studentId);
        return ResponseEntity.ok(hasSubmitted);
    }


    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deleteFeedbackById(@PathVariable Long id) {
        feedbackService.deleteFeedbackById(id);
        return ResponseEntity.ok("Feedback deleted successfully.");
    }

}
