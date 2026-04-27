//package org.kreyzon.stripe.service;
//
//import org.kreyzon.stripe.dto.*;
//import org.kreyzon.stripe.entity.*;
//import org.kreyzon.stripe.enums.QuestionTypes;
//import org.kreyzon.stripe.repository.*;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.util.List;
//import java.util.stream.Collectors;
//
//@Service
//public class AssessmentQuestionService {
//
//    @Autowired
//    private AssessmentQuestionRepository questionRepository;
//
//    @Autowired
//    private QuestionOptionRepository optionRepository;
//
//    @Autowired
//    private MatchPairRepository matchPairRepository;
//
//    @Transactional
//    public QuestionResponseDTO addQuestion(QuestionRequestDTO dto) {
//        AssessmentQuestion question = new AssessmentQuestion();
//        question.setTrentAssessmentId(dto.getTrentAssessmentId());
//        question.setQuestionText(dto.getQuestionText());
//        question.setQuestionType(QuestionTypes.valueOf(dto.getQuestionType()));
//        question.setMarks(dto.getMarks());
//        question.setOrderIndex(dto.getOrderIndex());
//        question.setModelAnswer(dto.getModelAnswer()); // add this line
//        question = questionRepository.save(question);
//
//        QuestionTypes type = question.getQuestionType();
//
//        // Save options for MCQ and TRUE_FALSE
//        if ((type == QuestionTypes.MCQ || type == QuestionTypes.TRUE_FALSE)
//                && dto.getOptions() != null) {
//            Long questionId = question.getId();
//            for (QuestionOptionDTO optDto : dto.getOptions()) {
//                QuestionOption opt = new QuestionOption();
//                opt.setQuestionId(questionId);
//                opt.setOptionText(optDto.getOptionText());
//                opt.setIsCorrect(optDto.getIsCorrect());
//                optionRepository.save(opt);
//            }
//        }
//
//        // Save match pairs for MATCH
//        if (type == QuestionTypes.MATCH && dto.getMatchPairs() != null) {
//            Long questionId = question.getId();
//            for (MatchPairDTO pairDto : dto.getMatchPairs()) {
//                MatchPair pair = new MatchPair();
//                pair.setQuestionId(questionId);
//                pair.setLeftItem(pairDto.getLeftItem());
//                pair.setRightItem(pairDto.getRightItem());
//                matchPairRepository.save(pair);
//            }
//        }
//
//        return buildResponseDTO(question);
//    }
//
//    public List<QuestionResponseDTO> getQuestionsByAssessment(Long trentAssessmentId) {
//        return questionRepository
//                .findByTrentAssessmentIdOrderByOrderIndex(trentAssessmentId)
//                .stream()
//                .map(this::buildResponseDTO)
//                .collect(Collectors.toList());
//    }
//
//    @Transactional
//    public QuestionResponseDTO updateQuestion(Long id, QuestionRequestDTO dto) {
//        AssessmentQuestion question = questionRepository.findById(id)
//                .orElseThrow(() -> new RuntimeException("Question not found"));
//
//        question.setQuestionText(dto.getQuestionText());
//        question.setQuestionType(QuestionTypes.valueOf(dto.getQuestionType()));
//        question.setMarks(dto.getMarks());
//        question.setOrderIndex(dto.getOrderIndex());
//        // AssessmentQuestionService.java — addQuestion() and updateQuestion():
//        question.setModelAnswer(dto.getModelAnswer()); // add this line
//        question = questionRepository.save(question);
//
//        // Clear and re-save options
//        optionRepository.deleteByQuestionId(id);
//        matchPairRepository.deleteByQuestionId(id);
//
//        QuestionTypes type = question.getQuestionType();
//
//        if ((type == QuestionTypes.MCQ || type == QuestionTypes.TRUE_FALSE)
//                && dto.getOptions() != null) {
//            for (QuestionOptionDTO optDto : dto.getOptions()) {
//                QuestionOption opt = new QuestionOption();
//                opt.setQuestionId(id);
//                opt.setOptionText(optDto.getOptionText());
//                opt.setIsCorrect(optDto.getIsCorrect());
//                optionRepository.save(opt);
//            }
//        }
//
//        if (type == QuestionTypes.MATCH && dto.getMatchPairs() != null) {
//            for (MatchPairDTO pairDto : dto.getMatchPairs()) {
//                MatchPair pair = new MatchPair();
//                pair.setQuestionId(id);
//                pair.setLeftItem(pairDto.getLeftItem());
//                pair.setRightItem(pairDto.getRightItem());
//                matchPairRepository.save(pair);
//            }
//        }
//
//        return buildResponseDTO(question);
//    }
//
//    @Transactional
//    public void deleteQuestion(Long id) {
//        optionRepository.deleteByQuestionId(id);
//        matchPairRepository.deleteByQuestionId(id);
//        questionRepository.deleteById(id);
//    }
//
//    // Build response DTO with options/pairs populated
//    private QuestionResponseDTO buildResponseDTO(AssessmentQuestion q) {
//        QuestionResponseDTO dto = new QuestionResponseDTO();
//        dto.setId(q.getId());
//        dto.setTrentAssessmentId(q.getTrentAssessmentId());
//        dto.setQuestionText(q.getQuestionText());
//        dto.setQuestionType(q.getQuestionType().name());
//        dto.setMarks(q.getMarks());
//        dto.setOrderIndex(q.getOrderIndex());
//
//        QuestionTypes type = q.getQuestionType();
//
//        if (type == QuestionTypes.MCQ || type == QuestionTypes.TRUE_FALSE) {
//            List<QuestionOptionDTO> opts = optionRepository.findByQuestionId(q.getId())
//                    .stream().map(o -> {
//                        QuestionOptionDTO d = new QuestionOptionDTO();
//                        d.setOptionText(o.getOptionText());
//                        d.setIsCorrect(o.getIsCorrect());
//                        return d;
//                    }).collect(Collectors.toList());
//            dto.setOptions(opts);
//        }
//
//        if (type == QuestionTypes.MATCH) {
//            List<MatchPairDTO> pairs = matchPairRepository.findByQuestionId(q.getId())
//                    .stream().map(p -> {
//                        MatchPairDTO d = new MatchPairDTO();
//                        d.setLeftItem(p.getLeftItem());
//                        d.setRightItem(p.getRightItem());
//                        return d;
//                    }).collect(Collectors.toList());
//            dto.setMatchPairs(pairs);
//        }
//
//        return dto;
//    }
//
//    // ADD THIS METHOD — deletes all questions for an assessment
//    @Transactional
//    public void deleteQuestionsByAssessmentId(Long trentAssessmentId) {
//        List<AssessmentQuestion> questions = questionRepository.findByTrentAssessmentIdOrderByOrderIndex(trentAssessmentId);
//        for (AssessmentQuestion q : questions) {
//            optionRepository.deleteByQuestionId(q.getId());
//            matchPairRepository.deleteByQuestionId(q.getId());
//            questionRepository.deleteById(q.getId());
//        }
//    }
//}

package org.kreyzon.stripe.service;

import org.kreyzon.stripe.dto.*;
import org.kreyzon.stripe.entity.*;
import org.kreyzon.stripe.enums.QuestionTypes;
import org.kreyzon.stripe.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AssessmentQuestionService {

    @Autowired
    private AssessmentQuestionRepository questionRepository;

    @Autowired
    private QuestionOptionRepository optionRepository;

    @Autowired
    private MatchPairRepository matchPairRepository;

    // ── Autowire StudentAnswerRepository so we can delete answers on question delete
    @Autowired
    private StudentAnswerRepository studentAnswerRepository;

    // ─────────────────────────────────────────────────────────────────────────
    // ADD question
    // ─────────────────────────────────────────────────────────────────────────
    @Transactional
    public QuestionResponseDTO addQuestion(QuestionRequestDTO dto) {
        AssessmentQuestion question = new AssessmentQuestion();
        question.setTrentAssessmentId(dto.getTrentAssessmentId());
        question.setQuestionText(dto.getQuestionText());
        question.setQuestionType(QuestionTypes.valueOf(dto.getQuestionType()));
        question.setMarks(dto.getMarks());
        question.setOrderIndex(dto.getOrderIndex());
        question.setModelAnswer(dto.getModelAnswer());
        question = questionRepository.save(question);

        QuestionTypes type = question.getQuestionType();

        if ((type == QuestionTypes.MCQ || type == QuestionTypes.TRUE_FALSE)
                && dto.getOptions() != null) {
            Long questionId = question.getId();
            for (QuestionOptionDTO optDto : dto.getOptions()) {
                QuestionOption opt = new QuestionOption();
                opt.setQuestionId(questionId);
                opt.setOptionText(optDto.getOptionText());
                opt.setIsCorrect(optDto.getIsCorrect());
                optionRepository.save(opt);
            }
        }

        if (type == QuestionTypes.MATCH && dto.getMatchPairs() != null) {
            Long questionId = question.getId();
            for (MatchPairDTO pairDto : dto.getMatchPairs()) {
                MatchPair pair = new MatchPair();
                pair.setQuestionId(questionId);
                pair.setLeftItem(pairDto.getLeftItem());
                pair.setRightItem(pairDto.getRightItem());
                matchPairRepository.save(pair);
            }
        }

        return buildResponseDTO(question, false);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // GET questions for assessment
    // shuffle=true  → for student quiz (right-side items shuffled)
    // shuffle=false → for admin/teacher preview (correct pairs shown as-is)
    // ─────────────────────────────────────────────────────────────────────────
    public List<QuestionResponseDTO> getQuestionsByAssessment(Long trentAssessmentId) {
        return questionRepository
                .findByTrentAssessmentIdOrderByOrderIndex(trentAssessmentId)
                .stream()
                .map(q -> buildResponseDTO(q, false))   // no shuffle for admin view
                .collect(Collectors.toList());
    }

    // NEW endpoint handler: get questions with shuffled MATCH options for students
    public List<QuestionResponseDTO> getQuestionsForStudent(Long trentAssessmentId) {
        return questionRepository
                .findByTrentAssessmentIdOrderByOrderIndex(trentAssessmentId)
                .stream()
                .map(q -> buildResponseDTO(q, true))    // shuffle for student view
                .collect(Collectors.toList());
    }

    // ─────────────────────────────────────────────────────────────────────────
    // UPDATE question
    // ─────────────────────────────────────────────────────────────────────────
    @Transactional
    public QuestionResponseDTO updateQuestion(Long id, QuestionRequestDTO dto) {
        AssessmentQuestion question = questionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Question not found"));

        question.setQuestionText(dto.getQuestionText());
        question.setQuestionType(QuestionTypes.valueOf(dto.getQuestionType()));
        question.setMarks(dto.getMarks());
        question.setOrderIndex(dto.getOrderIndex());
        question.setModelAnswer(dto.getModelAnswer());
        question = questionRepository.save(question);

        optionRepository.deleteByQuestionId(id);
        matchPairRepository.deleteByQuestionId(id);

        QuestionTypes type = question.getQuestionType();

        if ((type == QuestionTypes.MCQ || type == QuestionTypes.TRUE_FALSE)
                && dto.getOptions() != null) {
            for (QuestionOptionDTO optDto : dto.getOptions()) {
                QuestionOption opt = new QuestionOption();
                opt.setQuestionId(id);
                opt.setOptionText(optDto.getOptionText());
                opt.setIsCorrect(optDto.getIsCorrect());
                optionRepository.save(opt);
            }
        }

        if (type == QuestionTypes.MATCH && dto.getMatchPairs() != null) {
            for (MatchPairDTO pairDto : dto.getMatchPairs()) {
                MatchPair pair = new MatchPair();
                pair.setQuestionId(id);
                pair.setLeftItem(pairDto.getLeftItem());
                pair.setRightItem(pairDto.getRightItem());
                matchPairRepository.save(pair);
            }
        }

        return buildResponseDTO(question, false);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // DELETE single question
    // ─────────────────────────────────────────────────────────────────────────
    @Transactional
    public void deleteQuestion(Long id) {
        optionRepository.deleteByQuestionId(id);
        matchPairRepository.deleteByQuestionId(id);
        // Also delete any student answers for this question
        studentAnswerRepository.deleteByQuestionId(id);
        questionRepository.deleteById(id);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // DELETE all questions for an assessment (called when deleting assessment)
    // ─────────────────────────────────────────────────────────────────────────
    @Transactional
    public void deleteQuestionsByAssessmentId(Long trentAssessmentId) {
        List<AssessmentQuestion> questions =
                questionRepository.findByTrentAssessmentIdOrderByOrderIndex(trentAssessmentId);
        for (AssessmentQuestion q : questions) {
            optionRepository.deleteByQuestionId(q.getId());
            matchPairRepository.deleteByQuestionId(q.getId());
            studentAnswerRepository.deleteByQuestionId(q.getId());
            questionRepository.deleteById(q.getId());
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // BUILD response DTO
    // shuffle=true  → shuffles right-side items for MATCH (student view)
    // shuffle=false → returns pairs in order (admin/teacher view)
    // ─────────────────────────────────────────────────────────────────────────
    private QuestionResponseDTO buildResponseDTO(AssessmentQuestion q, boolean shuffleMatchItems) {
        QuestionResponseDTO dto = new QuestionResponseDTO();
        dto.setId(q.getId());
        dto.setTrentAssessmentId(q.getTrentAssessmentId());
        dto.setQuestionText(q.getQuestionText());
        dto.setQuestionType(q.getQuestionType().name());
        dto.setMarks(q.getMarks());
        dto.setOrderIndex(q.getOrderIndex());
        dto.setModelAnswer(q.getModelAnswer());

        QuestionTypes type = q.getQuestionType();

        if (type == QuestionTypes.MCQ || type == QuestionTypes.TRUE_FALSE) {
            List<QuestionOptionDTO> opts = optionRepository.findByQuestionId(q.getId())
                    .stream().map(o -> {
                        QuestionOptionDTO d = new QuestionOptionDTO();
                        d.setOptionText(o.getOptionText());
                        d.setIsCorrect(o.getIsCorrect());
                        return d;
                    }).collect(Collectors.toList());
            dto.setOptions(opts);
        }

        if (type == QuestionTypes.MATCH) {
            List<MatchPair> pairs = matchPairRepository.findByQuestionId(q.getId());

            // Always populate matchPairs (for admin/teacher who need correct answers)
            List<MatchPairDTO> pairDtos = pairs.stream().map(p -> {
                MatchPairDTO d = new MatchPairDTO();
                d.setLeftItem(p.getLeftItem());
                d.setRightItem(p.getRightItem());
                return d;
            }).collect(Collectors.toList());
            dto.setMatchPairs(pairDtos);

            // Build shuffledRightItems — right-side values in random order
            // Students use this list to populate their dropdown so order is never predictable
            List<String> rightItems = new ArrayList<>(
                    pairs.stream().map(MatchPair::getRightItem).collect(Collectors.toList())
            );
            if (shuffleMatchItems) {
                Collections.shuffle(rightItems);
            }
            dto.setShuffledRightItems(rightItems);
        }

        return dto;
    }
}