package org.kreyzon.stripe.controller;

import org.kreyzon.stripe.entity.GeneralFeedbackCreate;
import org.kreyzon.stripe.repository.GeneralFeedbackCreateRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/generalfeedbackcreate")
public class GeneralFeedbackCreateController {

    @Autowired
    private GeneralFeedbackCreateRepository generalFeedbackCreateRepository;

    @GetMapping("/")
    public List<GeneralFeedbackCreate> getAllGeneralFeedbackCreates() {
        return generalFeedbackCreateRepository.findAll();
    }

    @GetMapping("/{id}")
    public GeneralFeedbackCreate getGeneralFeedbackCreateById(@PathVariable(value = "id") Long generalFeedbackCreateId) {
        return generalFeedbackCreateRepository.findById(generalFeedbackCreateId)
                .orElseThrow(() -> new RuntimeException("GeneralFeedbackCreate not found with id: " + generalFeedbackCreateId));
    }

    @GetMapping("/batch/{batchId}")
    public ResponseEntity<?> getGeneralFeedbackCreateByBatchId(@PathVariable(value = "batchId") Long batchId) {
        List<GeneralFeedbackCreate> feedbackList = generalFeedbackCreateRepository.findByBatchId(batchId);

        if (feedbackList.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("No feedback found.");
        } else {
            return ResponseEntity.ok(feedbackList);
        }
    }


    @PostMapping("/")
    public GeneralFeedbackCreate createGeneralFeedbackCreate(@RequestBody GeneralFeedbackCreate generalFeedbackCreate) {
        return generalFeedbackCreateRepository.save(generalFeedbackCreate);
    }

    @PutMapping("/{id}")
    public GeneralFeedbackCreate updateGeneralFeedbackCreate(@PathVariable(value = "id") Long generalFeedbackCreateId,
                                                             @RequestBody GeneralFeedbackCreate generalFeedbackCreateDetails) {
        GeneralFeedbackCreate generalFeedbackCreate = generalFeedbackCreateRepository.findById(generalFeedbackCreateId)
                .orElseThrow(() -> new RuntimeException("GeneralFeedbackCreate not found with id: " + generalFeedbackCreateId));

        generalFeedbackCreate.setQuestions(generalFeedbackCreateDetails.getQuestions());
        generalFeedbackCreate.setBatchId(generalFeedbackCreateDetails.getBatchId());
        generalFeedbackCreate.setModuleName(generalFeedbackCreateDetails.getModuleName());
        generalFeedbackCreate.setDateTaken(generalFeedbackCreateDetails.getDateTaken());
        generalFeedbackCreate.setLectureName(generalFeedbackCreateDetails.getLectureName());

        return generalFeedbackCreateRepository.save(generalFeedbackCreate);
    }

    @DeleteMapping("/{id}")
    public void deleteGeneralFeedbackCreate(@PathVariable(value = "id") Long generalFeedbackCreateId) {
        GeneralFeedbackCreate generalFeedbackCreate = generalFeedbackCreateRepository.findById(generalFeedbackCreateId)
                .orElseThrow(() -> new RuntimeException("GeneralFeedbackCreate not found with id: " + generalFeedbackCreateId));

        generalFeedbackCreateRepository.delete(generalFeedbackCreate);
    }
}
