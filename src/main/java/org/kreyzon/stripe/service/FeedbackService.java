package org.kreyzon.stripe.service;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;

import org.kreyzon.stripe.dto.*;
import org.kreyzon.stripe.entity.*;
import org.kreyzon.stripe.enums.FeedbackType;
import org.kreyzon.stripe.enums.QuestionType;
import org.kreyzon.stripe.exceptions.BadRequestException;
import org.kreyzon.stripe.exceptions.DuplicateFeedbackException;
import org.kreyzon.stripe.exceptions.ResourceNotFoundException;
import org.kreyzon.stripe.repository.*;
import org.springframework.stereotype.Service;

import javax.transaction.Transactional;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.kreyzon.stripe.enums.FeedbackType.*;
import static org.kreyzon.stripe.enums.FeedbackType.MODULE;


@Service
public class FeedbackService {

    private final FeedbackFormRepository formRepo;
    private final FeedbackQuestionRepository questionRepo;
    private final StudentFeedbackRepository feedbackRepo;
    private final FeedbackAnswerRepository answerRepo;
    private final RegistrationAdvanceRepository registrationRepo;
    private final ObjectMapper objectMapper;

    public FeedbackService(FeedbackFormRepository formRepo, FeedbackQuestionRepository questionRepo, StudentFeedbackRepository feedbackRepo, FeedbackAnswerRepository answerRepo, RegistrationAdvanceRepository registrationRepo, ObjectMapper objectMapper) {
        this.formRepo = formRepo;
        this.questionRepo = questionRepo;
        this.feedbackRepo = feedbackRepo;
        this.answerRepo = answerRepo;
        this.registrationRepo = registrationRepo;
        this.objectMapper = objectMapper;
    }

    // ✅ CREATE FORM
    public FeedbackForm createForm(FeedbackFormDTO dto) {

        if (dto.getFeedbackType() == MODULE && dto.getModuleNumber() == null) {
            throw new BadRequestException("Module number required");
        }

        FeedbackForm form = new FeedbackForm();
        form.setTitle(dto.getTitle());
        form.setFeedbackType(dto.getFeedbackType());
        form.setBatchId(dto.getBatchId());
        form.setIntakeId(dto.getIntakeId());
        form.setModuleNumber(dto.getModuleNumber());
        form.setModuleName(dto.getModuleName());

        List<FeedbackQuestion> questions = dto.getQuestions().stream().map(q -> {
            FeedbackQuestion question = new FeedbackQuestion();
            question.setQuestionText(q.getQuestionText());
            question.setQuestionType(q.getQuestionType());
            question.setOrderIndex(q.getOrderIndex());
            question.setRequired(q.isRequired());
            question.setForm(form);

            if (q.getQuestionType() == QuestionType.MCQ) {
                try {
                    question.setMcqOptions(objectMapper.writeValueAsString(q.getMcqOptions()));
                } catch (Exception e) {
                    throw new BadRequestException("Invalid MCQ options");
                }
            }
            return question;
        }).toList();

        form.setQuestions(questions);
        return formRepo.save(form);
    }

//    // ✅ GET FORM
//    public FeedbackFormResponseDTO getForm(Long id) {
//        FeedbackForm form = formRepo.findById(id)
//                .orElseThrow(() -> new ResourceNotFoundException("Form not found"));
//
////        List<FeedbackQuestionDTO> qDtos = form.getQuestions().stream().map(q -> {
////            List<String> opts = null;
////            try {
////                if (q.getMcqOptions() != null)
////                    opts = objectMapper.readValue(q.getMcqOptions(), List.class);
////            } catch (Exception ignored) {}
////
////            return new FeedbackQuestionDTO(
////                    q.getId(),
////                    q.getQuestionText(),
////                    q.getQuestionType(),
////                    q.getOrderIndex(),
////                    opts,
////                    q.isRequired()
////            );
////        }).toList();
////
////        return new FeedbackFormResponseDTO(
////                form.getId(),
////                form.getTitle(),
////                form.getModuleName(),
////                form.getFeedbackType(),
////                qDtos
////        );
//
//        List<FeedbackQuestionDTO> qDtos = form.getQuestions().stream().map(q -> {
//
//            List<String> opts = null;
//
//            try {
//                if (q.getMcqOptions() != null) {
//                    opts = objectMapper.readValue(
//                            q.getMcqOptions(),
//                            new TypeReference<List<String>>() {}
//                    );
//                }
//            } catch (Exception ignored) {}
//
//            return new FeedbackQuestionDTO(
//                    q.getId(),
//                    q.getQuestionText(),
//                    q.getQuestionType(),
//                    q.getOrderIndex(),
//                    opts,
//                    q.isRequired()
//            );
//
//        }).toList();
//    }

    public List<FeedbackFormResponseDTO> getAllFormsWithQuestions() {

        List<FeedbackForm> forms = formRepo.findAll();

        return forms.stream().map(form -> {

            List<FeedbackQuestionDTO> questionDTOs = form.getQuestions().stream().map(q -> {

                List<String> options = null;

                try {
                    if (q.getMcqOptions() != null) {
                        options = objectMapper.readValue(
                                q.getMcqOptions(),
                                new TypeReference<List<String>>() {}
                        );
                    }
                } catch (Exception ignored) {}

                return new FeedbackQuestionDTO(
                        q.getId(),
                        q.getQuestionText(),
                        q.getQuestionType(),
                        q.getOrderIndex(),
                        options,
                        q.isRequired()
                );

            }).toList();

            return new FeedbackFormResponseDTO(
                    form.getId(),
                    form.getTitle(),
                    form.getModuleName(),
                    form.getFeedbackType(),
                    questionDTOs
            );

        }).toList();
    }

    public FeedbackFormResponseDTO getForm(Long id) {

        FeedbackForm form = formRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Form not found"));

        List<FeedbackQuestionDTO> qDtos = form.getQuestions().stream().map(q -> {

            List<String> opts = null;

            try {
                if (q.getMcqOptions() != null) {
                    opts = objectMapper.readValue(
                            q.getMcqOptions(),
                            new TypeReference<List<String>>() {}
                    );
                }
            } catch (Exception ignored) {}

            return new FeedbackQuestionDTO(
                    q.getId(),
                    q.getQuestionText(),
                    q.getQuestionType(),
                    q.getOrderIndex(),
                    opts,
                    q.isRequired()
            );

        }).toList();

        // ✅ THIS WAS MISSING
        return new FeedbackFormResponseDTO(
                form.getId(),
                form.getTitle(),
                form.getModuleName(),
                form.getFeedbackType(),
                qDtos
        );
    }

    // ✅ GET FORM BY MODULE
    public FeedbackFormResponseDTO getByModule(Long batchId, Integer module) {
        FeedbackForm form = formRepo.findByBatchIdAndModuleNumber(batchId, module)
                .orElseThrow(() -> new ResourceNotFoundException("Form not found"));
        return getForm(form.getId());
    }

    // ✅ GET FORM BY TYPE
    public FeedbackFormResponseDTO getByType(FeedbackType type) {
        FeedbackForm form = formRepo.findByFeedbackType(type)
                .orElseThrow(() -> new ResourceNotFoundException("Form not found"));
        return getForm(form.getId());
    }

    public FeedbackResponseDTO getFormattedResponses(Long formId) {

        FeedbackForm form = formRepo.findById(formId)
                .orElseThrow(() -> new ResourceNotFoundException("Form not found"));

        List<StudentFeedback> feedbackList =
                feedbackRepo.findByFeedbackForm_Id(formId);

        // 🟢 Questions
        List<QuestionSummaryDTO> questions = form.getQuestions().stream().map(q -> {

            List<String> options = null;

            try {
                if (q.getMcqOptions() != null) {
                    options = objectMapper.readValue(
                            q.getMcqOptions(),
                            new TypeReference<List<String>>() {}
                    );
                }
            } catch (Exception ignored) {}

            return new QuestionSummaryDTO(
                    q.getId(),
                    q.getQuestionText(),
                    q.getQuestionType(),
                    options,
                    q.getOrderIndex()
            );

        }).toList();

        // 🔵 Responses
        List<FeedbackResponseEntryDTO> responses = feedbackList.stream().map(f -> {

            FeedbackResponseEntryDTO entry = new FeedbackResponseEntryDTO();

            entry.setStudentFeedbackId(f.getId());
            entry.setStudentId(f.getStudentId());
            entry.setStudentName(f.getStudentName());
            entry.setBatchId(f.getBatchId());
            entry.setIntakeId(f.getIntakeId());
            entry.setSubmittedAt(f.getSubmittedAt());

            Map<Long, String> answerMap = f.getAnswers().stream()
                    .collect(Collectors.toMap(
                            a -> a.getQuestion().getId(),
                            a -> a.getMcqSelectedOption() != null
                                    ? a.getMcqSelectedOption()
                                    : a.getAnswerText()
                    ));

            entry.setAnswers(answerMap);

            return entry;

        }).toList();

        FeedbackResponseDTO dto = new FeedbackResponseDTO();
        dto.setFeedbackType(form.getFeedbackType());
        dto.setQuestions(questions);
        dto.setResponses(responses);

        return dto;
    }

    // ✅ SUBMIT
    public void submit(FeedbackSubmitDTO dto) {

        if (dto.getAnswers() == null || dto.getAnswers().isEmpty())
            throw new BadRequestException("Answers required");

        FeedbackForm form = formRepo.findById(dto.getFormId())
                .orElseThrow(() -> new ResourceNotFoundException("Form not found"));

        if (feedbackRepo.existsByStudentIdAndFeedbackForm_Id(dto.getStudentId(), dto.getFormId()))
            throw new DuplicateFeedbackException("Already submitted");

        RegistrationAdvance reg = registrationRepo.findByStudent_Id(dto.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

        StudentFeedback feedback = new StudentFeedback();
        feedback.setStudentId(dto.getStudentId());
        feedback.setStudentName(reg.getName());
        feedback.setBatchId(reg.getBatch().getId());
        feedback.setIntakeId(reg.getIntakeId());
        feedback.setFeedbackForm(form);

        feedbackRepo.save(feedback);

        List<FeedbackAnswer> answers = dto.getAnswers().stream().map(a -> {

            FeedbackQuestion q = questionRepo.findById(a.getQuestionId())
                    .orElseThrow(() -> new ResourceNotFoundException("Question not found"));

            if (!q.getForm().getId().equals(form.getId()))
                throw new BadRequestException("Invalid question for this form");

            if (q.isRequired()) {
                if (q.getQuestionType() == QuestionType.MCQ && a.getMcqSelectedOption() == null)
                    throw new BadRequestException("MCQ required");

                if (q.getQuestionType() == QuestionType.TEXT &&
                        (a.getAnswerText() == null || a.getAnswerText().isBlank()))
                    throw new BadRequestException("Text required");
            }

            FeedbackAnswer ans = new FeedbackAnswer();
            ans.setStudentFeedback(feedback);
            ans.setQuestion(q);
            ans.setAnswerText(a.getAnswerText());
            ans.setMcqSelectedOption(a.getMcqSelectedOption());

            return ans;
        }).toList();

        answerRepo.saveAll(answers);
    }

    // ✅ GET RESPONSES
    public List<StudentFeedback> getResponses(Long formId) {
        return feedbackRepo.findByFeedbackForm_Id(formId);
    }

    // ✅ DELETE
    public void delete(Long id) {
        if (!feedbackRepo.existsById(id))
            throw new ResourceNotFoundException("Feedback not found");
        feedbackRepo.deleteById(id);
    }

//    public List<EligibleFormDTO> getEligibleForms(Long batchId, String intakeId, Long studentId) {
//
//        List<FeedbackForm> allActive = formRepo.findByActiveTrue();   // see repo note below
//
//        return allActive.stream()
//                .filter(form -> isEligible(form, batchId, intakeId))
//                .map(form -> toEligibleDTO(form, studentId))
//                .collect(Collectors.toList());
//    }
//
//    private boolean isEligible(FeedbackForm form, Long batchId, String intakeId) {
//        return switch (form.getFeedbackType()) {
//            case ALUMNI -> true;   // all students can see alumni forms
//            case COURSE -> {
//                boolean batchMatch  = batchId  != null && batchId.equals(form.getBatchId());
//                boolean intakeMatch = intakeId != null && intakeId.equals(form.getIntakeId());
//                // If the form has no intakeId set it applies to the whole batch
//                boolean batchOnlyForm = form.getIntakeId() == null || form.getIntakeId().isBlank();
//                yield batchMatch && (batchOnlyForm || intakeMatch);
//            }
//            case MODULE -> batchId != null && batchId.equals(form.getBatchId());
//        };
//    }

    public List<EligibleFormDTO> getEligibleForms(Long batchId, String intakeId, Long studentId) {

        // Fetch student status if studentId is provided
        String studentStatus = null;
        if (studentId != null) {
            studentStatus = registrationRepo.findByStudent_Id(studentId)
                    .map(reg -> reg.getStatus())
                    .orElse(null);
        }

        final String finalStudentStatus = studentStatus;
        List<FeedbackForm> allActive = formRepo.findByActiveTrue();

        return allActive.stream()
                .filter(form -> isEligible(form, batchId, intakeId, finalStudentStatus))
                .map(form -> toEligibleDTO(form, studentId))
                .collect(Collectors.toList());
    }

    private boolean isEligible(FeedbackForm form, Long batchId, String intakeId, String studentStatus) {
        return switch (form.getFeedbackType()) {
            case ALUMNI -> "Alumni".equalsIgnoreCase(studentStatus);
            case COURSE -> {
                boolean batchMatch  = batchId  != null && batchId.equals(form.getBatchId());
                boolean intakeMatch = intakeId != null && intakeId.equals(form.getIntakeId());
                boolean batchOnlyForm = form.getIntakeId() == null || form.getIntakeId().isBlank();
                yield batchMatch && (batchOnlyForm || intakeMatch);
            }
            case MODULE -> batchId != null && batchId.equals(form.getBatchId());
        };
    }

    private EligibleFormDTO toEligibleDTO(FeedbackForm form, Long studentId) {

        List<FeedbackQuestionDTO> qDtos = form.getQuestions().stream().map(q -> {
            List<String> opts = null;
            try {
                if (q.getMcqOptions() != null)
                    opts = objectMapper.readValue(q.getMcqOptions(), new TypeReference<List<String>>() {});
            } catch (Exception ignored) {}
            return new FeedbackQuestionDTO(
                    q.getId(), q.getQuestionText(), q.getQuestionType(),
                    q.getOrderIndex(), opts, q.isRequired()
            );
        }).toList();

        boolean completed = studentId != null &&
                feedbackRepo.existsByStudentIdAndFeedbackForm_Id(studentId, form.getId());

        return new EligibleFormDTO(
                form.getId(), form.getTitle(), form.getFeedbackType(),
                form.getBatchId(), form.getIntakeId(),
                form.getModuleNumber(), form.getModuleName(),
                qDtos, completed
        );
    }

    // EDIT FORM
//    public FeedbackForm updateForm(Long formId, FeedbackFormDTO dto) {
//        FeedbackForm form = formRepo.findById(formId)
//                .orElseThrow(() -> new ResourceNotFoundException("Form not found"));
//
//        form.setTitle(dto.getTitle());
//
//        // Update existing questions, add new ones
//        List<FeedbackQuestion> existingQuestions = form.getQuestions();
//        existingQuestions.clear();
//
//        List<FeedbackQuestion> updatedQuestions = new ArrayList<>();
//        for (int i = 0; i < dto.getQuestions().size(); i++) {
//            FeedbackQuestionDTO q = dto.getQuestions().get(i);
//            FeedbackQuestion question = new FeedbackQuestion();
//            question.setQuestionText(q.getQuestionText());
//            question.setQuestionType(q.getQuestionType());
//            question.setOrderIndex(i + 1); // auto order
//            question.setRequired(q.isRequired());
//            question.setForm(form);
//            if (q.getQuestionType() == QuestionType.MCQ) {
//                try {
//                    question.setMcqOptions(objectMapper.writeValueAsString(q.getMcqOptions()));
//                } catch (Exception e) {
//                    throw new BadRequestException("Invalid MCQ options");
//                }
//            }
//            updatedQuestions.add(question);
//        }
//
//        form.getQuestions().addAll(updatedQuestions);
//        return formRepo.save(form);
//    }

//    public FeedbackForm updateForm(Long formId, FeedbackFormDTO dto) {
//
//        FeedbackForm form = formRepo.findById(formId)
//                .orElseThrow(() -> new ResourceNotFoundException("Form not found"));
//
//        form.setTitle(dto.getTitle());
//
//        Map<Long, FeedbackQuestion> existingMap = form.getQuestions().stream()
//                .collect(Collectors.toMap(FeedbackQuestion::getId, q -> q));
//
//        List<FeedbackQuestion> finalQuestions = new ArrayList<>();
//
//        for (FeedbackQuestionDTO qDto : dto.getQuestions()) {
//
//            if (qDto.getId() != null && existingMap.containsKey(qDto.getId())) {
//
//                // ✅ UPDATE EXISTING
//                FeedbackQuestion q = existingMap.get(qDto.getId());
//                q.setQuestionText(qDto.getQuestionText());
//                q.setQuestionType(qDto.getQuestionType());
//                q.setRequired(qDto.isRequired());
//
//                finalQuestions.add(q);
//
//            } else {
//
//                // ✅ NEW QUESTION
//                FeedbackQuestion newQ = new FeedbackQuestion();
//                newQ.setQuestionText(qDto.getQuestionText());
//                newQ.setQuestionType(qDto.getQuestionType());
//                newQ.setRequired(qDto.isRequired());
//                newQ.setForm(form);
//
//                finalQuestions.add(newQ);
//            }
//        }
//
//        form.setQuestions(finalQuestions);
//
//        return formRepo.save(form);
//    }

    @Transactional
    public void updateForm(Long id, FeedbackFormDTO dto) {

        FeedbackForm form = formRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Form not found"));

        // Update basic fields
        form.setTitle(dto.getTitle());
        form.setFeedbackType(dto.getFeedbackType());
        form.setBatchId(dto.getBatchId());
        form.setIntakeId(dto.getIntakeId());
        form.setModuleNumber(dto.getModuleNumber());
        form.setModuleName(dto.getModuleName());

        // 🔥 CRITICAL FIX STARTS HERE

        // Step 1: clear existing questions (safe with orphanRemoval)
        form.getQuestions().clear();

        // Step 2: add new questions
        for (FeedbackQuestionDTO q : dto.getQuestions()) {

            FeedbackQuestion question = new FeedbackQuestion();
            question.setQuestionText(q.getQuestionText());
            question.setQuestionType(q.getQuestionType());
            question.setOrderIndex(q.getOrderIndex());
            question.setRequired(q.isRequired());
            question.setForm(form); // VERY IMPORTANT

            if (q.getQuestionType() == QuestionType.MCQ) {
                try {
                    question.setMcqOptions(objectMapper.writeValueAsString(q.getMcqOptions()));
                } catch (Exception e) {
                    throw new RuntimeException("Invalid MCQ options");
                }
            }

            form.getQuestions().add(question); // ✅ DO NOT use setQuestions
        }

        // Step 3: save
        formRepo.save(form);
    }

    // DELETE FORM with submission check
    public void deleteForm(Long formId) {
        FeedbackForm form = formRepo.findById(formId)
                .orElseThrow(() -> new ResourceNotFoundException("Form not found"));

        boolean hasSubmissions = feedbackRepo.existsByFeedbackForm_Id(formId);
        if (hasSubmissions) {
            throw new BadRequestException(
                    "Cannot delete this form — students have already submitted responses. " +
                            "Please deactivate it instead."
            );
        }

        formRepo.deleteById(formId);
    }
}
