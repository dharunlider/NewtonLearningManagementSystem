package org.kreyzon.stripe.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.kreyzon.stripe.dto.*;
import org.kreyzon.stripe.entity.*;
import org.kreyzon.stripe.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class StudentQuizService {

    @Autowired
    private StudentAnswerRepository answerRepository;

    @Autowired
    private AssessmentQuestionRepository questionRepository;

    @Autowired
    private QuestionOptionRepository optionRepository;

    @Autowired
    private MatchPairRepository matchPairRepository;

    @Transactional
    public QuizResultDTO submitQuiz(QuizSubmissionRequestDTO request) {

        // Prevent re-submission
        if (answerRepository.existsByStudentIdAndTrentAssessmentId(
                request.getStudentId(), request.getTrentAssessmentId())) {
            throw new RuntimeException("Quiz already submitted.");
        }

        long totalMarks = 0;
        long earnedMarks = 0;
        List<QuizResultDTO.AnswerResultDTO> results = new ArrayList<>();

        for (AnswerItemDTO item : request.getAnswers()) {
            AssessmentQuestion question = questionRepository.findById(item.getQuestionId())
                    .orElse(null);
            if (question == null) continue;

            boolean isCorrect = false;
            long marks = question.getMarks() != null ? question.getMarks() : 0;

            switch (question.getQuestionType()) {
                case MCQ:
                case TRUE_FALSE:
                    // Check if the selected option is correct
                    isCorrect = optionRepository.findByQuestionId(question.getId())
                            .stream()
                            .anyMatch(opt ->
                                    opt.getOptionText().equalsIgnoreCase(item.getAnswer())
                                            && Boolean.TRUE.equals(opt.getIsCorrect()));
                    break;

                case MATCH:
                    // Answer format: JSON {"Java":"Language","HTML":"Markup"}
                    isCorrect = gradeMatchAnswer(question.getId(), item.getAnswer());
                    break;

                case SHORT_ANSWER:
                    // Manual grading — always false until teacher reviews
                    isCorrect = false;
                    break;
            }

            long awarded = isCorrect ? marks : 0;
            totalMarks += marks;
            earnedMarks += awarded;

            StudentAnswer answer = new StudentAnswer();
            answer.setStudentId(request.getStudentId());
            answer.setTrentAssessmentId(request.getTrentAssessmentId());
            answer.setQuestionId(item.getQuestionId());
            answer.setAnswer(item.getAnswer());
            answer.setIsCorrect(isCorrect);
            answer.setMarksAwarded(awarded);
            answer.setBatchId(request.getBatchId());
            answer.setIntakeId(request.getIntakeId());
            answerRepository.save(answer);

            QuizResultDTO.AnswerResultDTO resultDTO = new QuizResultDTO.AnswerResultDTO();
            resultDTO.setQuestionId(item.getQuestionId());
            resultDTO.setYourAnswer(item.getAnswer());
            resultDTO.setIsCorrect(isCorrect);
            resultDTO.setMarksAwarded(awarded);
            results.add(resultDTO);
        }

        QuizResultDTO result = new QuizResultDTO();
        result.setStudentId(request.getStudentId());
        result.setTrentAssessmentId(request.getTrentAssessmentId());
        result.setTotalMarks(totalMarks);
        result.setEarnedMarks(earnedMarks);
        result.setPercentage(totalMarks > 0 ? (earnedMarks * 100.0 / totalMarks) : 0);
        result.setAnswerResults(results);
        return result;
    }

    private boolean gradeMatchAnswer(Long questionId, String answerJson) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            Map<String, String> studentMap = mapper.readValue(answerJson, Map.class);
            List<MatchPair> correctPairs = matchPairRepository.findByQuestionId(questionId);

            for (MatchPair pair : correctPairs) {
                String studentAnswer = studentMap.get(pair.getLeftItem());
                if (studentAnswer == null ||
                        !studentAnswer.equalsIgnoreCase(pair.getRightItem())) {
                    return false;
                }
            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public List<StudentAnswer> getStudentResults(Long studentId, Long assessmentId) {
        return answerRepository.findByStudentIdAndTrentAssessmentId(studentId, assessmentId);
    }

    public List<StudentAnswer> getAllResultsForAssessment(Long assessmentId) {
        return answerRepository.findByTrentAssessmentId(assessmentId);
    }


}