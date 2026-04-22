package org.kreyzon.stripe.controller;

import org.kreyzon.stripe.entity.GeneralFeedbackStudent;
import org.kreyzon.stripe.repository.GeneralFeedbackStudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/generalfeedback")
public class GeneralFeedbackStudentController {

    @Autowired
    private GeneralFeedbackStudentRepository generalFeedbackStudentRepository;

    @GetMapping("/")
    public List<GeneralFeedbackStudent> getAllGeneralFeedbackStudents() {
        return generalFeedbackStudentRepository.findAll();
    }

    @GetMapping("/{id}")
    public GeneralFeedbackStudent getGeneralFeedbackStudentById(@PathVariable(value = "id") Long generalFeedbackStudentId) {
        return generalFeedbackStudentRepository.findById(generalFeedbackStudentId)
                .orElseThrow(() -> new RuntimeException("GeneralFeedbackStudent not found with id: " + generalFeedbackStudentId));
    }

    @PostMapping("/")
    public GeneralFeedbackStudent createGeneralFeedbackStudent(@RequestBody GeneralFeedbackStudent generalFeedbackStudent) {
        return generalFeedbackStudentRepository.save(generalFeedbackStudent);
    }

    @PutMapping("/{id}")
    public GeneralFeedbackStudent updateGeneralFeedbackStudent(@PathVariable(value = "id") Long generalFeedbackStudentId,
                                                               @RequestBody GeneralFeedbackStudent generalFeedbackStudentDetails) {
        GeneralFeedbackStudent generalFeedbackStudent = generalFeedbackStudentRepository.findById(generalFeedbackStudentId)
                .orElseThrow(() -> new RuntimeException("GeneralFeedbackStudent not found with id: " + generalFeedbackStudentId));

        generalFeedbackStudent.setFeedbackId(generalFeedbackStudentDetails.getFeedbackId());
        generalFeedbackStudent.setStudentId(generalFeedbackStudentDetails.getStudentId());
        generalFeedbackStudent.setBatchId(generalFeedbackStudentDetails.getBatchId());
        generalFeedbackStudent.setStudentName(generalFeedbackStudentDetails.getStudentName());
        generalFeedbackStudent.setQuestions(generalFeedbackStudentDetails.getQuestions());
        generalFeedbackStudent.setAnswers(generalFeedbackStudentDetails.getAnswers());

        return generalFeedbackStudentRepository.save(generalFeedbackStudent);
    }

    @DeleteMapping("/{id}")
    public void deleteGeneralFeedbackStudent(@PathVariable(value = "id") Long generalFeedbackStudentId) {
        GeneralFeedbackStudent generalFeedbackStudent = generalFeedbackStudentRepository.findById(generalFeedbackStudentId)
                .orElseThrow(() -> new RuntimeException("GeneralFeedbackStudent not found with id: " + generalFeedbackStudentId));

        generalFeedbackStudentRepository.delete(generalFeedbackStudent);
    }

    @GetMapping("/batch/{batchId}")
    public List<GeneralFeedbackStudent> getFeedbackDetailsByBatchId(@PathVariable(value = "batchId") Long batchId) {
        return generalFeedbackStudentRepository.findByBatchId(batchId);
    }

    @GetMapping("/student/{studentId}")
    public List<GeneralFeedbackStudent> getFeedbackAnswersByStudentId(@PathVariable(value = "studentId") Long studentId) {
        return generalFeedbackStudentRepository.findByStudentId(studentId);
    }

    @GetMapping("/feedback/{feedbackId}")
    public List<GeneralFeedbackStudent> getFeedbackByFeedbackId(@PathVariable(value = "feedbackId") Long feedbackId) {
        return generalFeedbackStudentRepository.findByFeedbackId(feedbackId);
    }
}
