package org.kreyzon.stripe.controller;

import org.kreyzon.stripe.dto.FeedbackQuestionDTO;
import org.kreyzon.stripe.entity.FeedbackQuestion;
import org.kreyzon.stripe.repository.FeedbackQuestionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/feedback-questions")
public class FeedbackQuestionController {

    @Autowired
    private FeedbackQuestionRepository repository;

    // Create
    @PostMapping
    public FeedbackQuestion createQuestion(@RequestBody FeedbackQuestionDTO dto) {
        FeedbackQuestion question = new FeedbackQuestion();
        question.setQuestionText(dto.getQuestionText());
        return repository.save(question);
    }

    // Read All
    @GetMapping
    public List<FeedbackQuestion> getAllQuestions() {
        return repository.findAll();
    }

    // Read by ID
    @GetMapping("/{id}")
    public ResponseEntity<FeedbackQuestion> getQuestionById(@PathVariable Long id) {
        Optional<FeedbackQuestion> question = repository.findById(id);
        return question.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Update
    @PutMapping("/{id}")
    public ResponseEntity<FeedbackQuestion> updateQuestion(@PathVariable Long id,
                                                           @RequestBody FeedbackQuestionDTO dto) {
        Optional<FeedbackQuestion> optionalQuestion = repository.findById(id);
        if (optionalQuestion.isPresent()) {
            FeedbackQuestion question = optionalQuestion.get();
            question.setQuestionText(dto.getQuestionText());
            return ResponseEntity.ok(repository.save(question));
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // Delete
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteQuestion(@PathVariable Long id) {
        if (repository.existsById(id)) {
            repository.deleteById(id);
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}
