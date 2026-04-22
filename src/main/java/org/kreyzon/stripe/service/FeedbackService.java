package org.kreyzon.stripe.service;
import lombok.RequiredArgsConstructor;

import org.kreyzon.stripe.dto.FeedbackResponseDTO;
import org.kreyzon.stripe.dto.FeedbackResponseEntryDTO;
import org.kreyzon.stripe.dto.FeedbackSubmitDTO;
import org.kreyzon.stripe.entity.*;
import org.kreyzon.stripe.repository.FeedbackAnswerRepository;
import org.kreyzon.stripe.repository.FeedbackQuestionRepository;
import org.kreyzon.stripe.repository.RegistrationAdvanceRepository;
import org.kreyzon.stripe.repository.StudentFeedbackRepository;
import org.springframework.stereotype.Service;

import javax.transaction.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FeedbackService {
    private final RegistrationAdvanceRepository registrationRepo;
    private final StudentFeedbackRepository feedbackRepo;
    private final FeedbackAnswerRepository answerRepo;
    private final FeedbackQuestionRepository questionRepo;

    public List<StudentFeedback> getFeedbackByIntake(String intakeId) {
        return feedbackRepo.findByIntakeId(intakeId);
    }

    public List<StudentFeedback> getFeedbackByBatchId(Long batchId) {
        return feedbackRepo.findByBatchId(batchId);
    }

    @Transactional
    public void submitFeedback(FeedbackSubmitDTO dto) {

        // Find RegistrationAdvance using studentId
        RegistrationAdvance reg = registrationRepo.findByStudent_Id(dto.getStudentId())
                .orElseThrow(() -> new RuntimeException("Registration not found for student ID: " + dto.getStudentId()));

        boolean alreadySubmitted = feedbackRepo.existsByStudentId(dto.getStudentId());
        if (alreadySubmitted) {
            throw new RuntimeException("Feedback already submitted for student ID: ");
        }

        // Create and save the feedback
        StudentFeedback feedback = new StudentFeedback();
        feedback.setRegistrationAdvance(reg);
        feedback.setStudentName(reg.getName());
        feedback.setIntakeId(reg.getIntakeId());
        feedback.setBatchId(reg.getBatch().getId());
        feedback.setStudentId(dto.getStudentId());
        feedback.setSubmittedAt(LocalDateTime.now());
        feedbackRepo.save(feedback);

        // Map and save the answers
        List<FeedbackAnswer> answers = dto.getAnswers().stream().map(a -> {
            FeedbackQuestion question = questionRepo.findById(a.getQuestionId())
                    .orElseThrow(() -> new RuntimeException("Question not found: " + a.getQuestionId()));
            FeedbackAnswer answer = new FeedbackAnswer();
            answer.setStudentFeedback(feedback);
            answer.setQuestion(question);
            answer.setAnswerText(a.getAnswerText());
            return answer;
        }).toList();

        answerRepo.saveAll(answers);
    }

    public FeedbackResponseDTO getFormattedFeedbackByIntake(String intakeId) {
        List<StudentFeedback> feedbackList = feedbackRepo.findByIntakeId(intakeId);
        return buildFeedbackResponse(feedbackList);
    }

    public FeedbackResponseDTO getFormattedFeedbackByBatch(Long batchId) {
        List<StudentFeedback> feedbackList = feedbackRepo.findByBatchId(batchId);
        return buildFeedbackResponse(feedbackList);
    }

    private FeedbackResponseDTO buildFeedbackResponse(List<StudentFeedback> feedbackList) {
        List<FeedbackQuestion> allQuestions = questionRepo.findAll();

        Map<Long, String> questionMap = allQuestions.stream()
                .collect(Collectors.toMap(FeedbackQuestion::getId, FeedbackQuestion::getQuestionText));

        List<FeedbackResponseEntryDTO> responses = feedbackList.stream().map(feedback -> {
            FeedbackResponseEntryDTO entry = new FeedbackResponseEntryDTO();
            entry.setStudentFeedbackId(feedback.getId());
            entry.setBatchId(feedback.getBatchId());
            entry.setStudentName(feedback.getStudentName());
            entry.setSubmittedAt(feedback.getSubmittedAt());

            Map<Long, String> answerMap = feedback.getAnswers().stream()
                    .collect(Collectors.toMap(
                            fa -> fa.getQuestion().getId(),
                            FeedbackAnswer::getAnswerText
                    ));

            entry.setAnswers(answerMap);
            return entry;
        }).toList();

        FeedbackResponseDTO dto = new FeedbackResponseDTO();
        dto.setQuestions(questionMap);
        dto.setResponses(responses);
        return dto;
    }


    public boolean hasSubmittedFeedback(Long studentId) {
        return feedbackRepo.existsByStudentId(studentId);
    }


    public void deleteFeedbackById(Long id) {
        if (!feedbackRepo.existsById(id)) {
            throw new RuntimeException("Feedback not found with ID: " + id);
        }
        feedbackRepo.deleteById(id);
    }

}
