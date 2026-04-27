package org.kreyzon.stripe.service;

import org.kreyzon.stripe.dto.StudentSubmissionRequestDTO;
import org.kreyzon.stripe.entity.RegistrationAdvance;
import org.kreyzon.stripe.entity.StudentNotification;
import org.kreyzon.stripe.entity.StudentSubmission;
import org.kreyzon.stripe.repository.RegistrationAdvanceRepository;
import org.kreyzon.stripe.repository.StudentNotificationRepository;
import org.kreyzon.stripe.repository.StudentSubmissionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class StudentSubmissionService {
    @Autowired
    private StudentSubmissionRepository repository;

    @Autowired
    private StudentNotificationRepository studentNotificationRepository;

    @Autowired
    private RegistrationAdvanceRepository registrationAdvanceRepository;

    @Autowired
    private JavaMailSender mailSender;

    public String uploadSubmission(StudentSubmissionRequestDTO request) {
        StudentSubmission submission = new StudentSubmission();
        submission.setStudentId(request.getStudentId());
        submission.setTrentAssessmentId(request.getTrentAssessmentId());
        submission.setUrl(request.getUrl());
        submission.setBatchId(request.getBatchId());
        submission.setIntakeId(request.getIntakeId());
        submission.setModuleName(request.getModuleName());
        repository.save(submission);
        return "Submission uploaded: " + request.getUrl();
    }

    public List<StudentSubmission> getSubmissionsByAssessmentId(Long trentAssessmentId) {
        return repository.findByTrentAssessmentId(trentAssessmentId);
    }

    public List<StudentSubmission> getSubmissionsByStudentId(Long studentId) {
        return repository.findByStudentId(studentId);
    }

    public List<StudentSubmission> getSubmissionsByBatch(Long batchId) {
        return repository.findByBatchId(batchId);
    }

    public List<StudentSubmission> getSubmissionsByIntake(String intakeId) {
        return repository.findByIntakeId(intakeId);
    }

    public List<StudentSubmission> getSubmissionsByBatchAndIntake(Long batchId, String intakeId) {
        return repository.findByBatchIdAndIntakeId(batchId, intakeId);
    }

    public String updateSubmissionProgress(Long id, StudentSubmissionRequestDTO request) {
        Optional<StudentSubmission> optionalSubmission = repository.findById(id);
        if (optionalSubmission.isPresent()) {
            StudentSubmission submission = optionalSubmission.get();
            submission.setGrade(request.getGrade());
            submission.setComments(request.getComments());
            submission.setApprover(request.getApprover());
            submission.setApprovedAt(LocalDateTime.now());
            repository.save(submission);

            // Create a new StudentNotification
            StudentNotification studentNotification = new StudentNotification(
                    null,  // ID (auto-generated)
                    request.getGrade(),
                    submission.getBatchId(),
                    id,
                    request.getComments(),
                    request.getApprover(),
                    false, // seen status (default false)
                    submission.getStudentId(),
                    submission.getIntakeId(),
                    request.getModuleName(),
                    LocalDateTime.now()
            );
            // Save the notification
            studentNotificationRepository.save(studentNotification);

            try {
                sendNotificationGradeForStudent(submission.getStudentId(), request.getApprover(), request.getGrade(), request.getModuleName(), request.getComments());
            } catch (MessagingException | IOException e) {
                e.printStackTrace(); // Log the error
                return "Submission progress updated, but email notification failed.";
            }

            return "Submission progress updated successfully.";
        }
        return "Submission not found.";
    }

    public void sendNotificationGradeForStudent(Long registrationAdvanceId, String approverName, Long grade, String moduleName, String comments) throws MessagingException, IOException {
        // Fetch the RegistrationAdvance entity
        RegistrationAdvance registrationAdvance = registrationAdvanceRepository.findById(registrationAdvanceId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid registration advance ID"));

        // Get the student's email address
        String studentEmail = registrationAdvance.getEmail(); // Assuming `email` is a field in RegistrationAdvance

        // Send the email with the latest CourseFee details
        sendNotificationGrade(studentEmail, approverName, grade, moduleName,registrationAdvance,comments);
    }

    public void sendNotificationGrade(String recipientEmail, String approverName, Long grade, String moduleName,RegistrationAdvance registrationAdvance , String comments) throws MessagingException, IOException {
        MimeMessage mimeMessage = mailSender.createMimeMessage();
        MimeMessageHelper messageHelper = new MimeMessageHelper(mimeMessage, true);

        ClassPathResource logoResource = new ClassPathResource("Company Logo1.jpg"); // Path to the logo image
        messageHelper.addInline("companyLogo", logoResource); // The "logo" matches the CID in the HTML body

        // Compose the email content with improved styling
        String emailContent = "<div style='font-family: Arial, sans-serif; color: #333; line-height: 1.6; font-size: 14px;'>"
                + "<p>Dear "+registrationAdvance.getName()+",</p>"
                + "<p>We are pleased to inform you that your mark has been updated.</p>"

                + "<table style='border-collapse: collapse; width: 100%; margin-top: 10px;'>"
                + "    <tr>"
                + "        <td style='padding: 8px; border: 1px solid #ddd; background: #f8f8f8;'><strong>Module Name</strong></td>"
                + "        <td style='padding: 8px; border: 1px solid #ddd;'>" + moduleName + "</td>"
                + "    </tr>"
                + "    <tr>"
                + "        <td style='padding: 8px; border: 1px solid #ddd; background: #f8f8f8;'><strong>Marks</strong></td>"
                + "        <td style='padding: 8px; border: 1px solid #ddd;'><strong style='color: #007bff;'>" + grade + "/100</strong></td>"
                + "    </tr>"
                + "    <tr>"
                + "        <td style='padding: 8px; border: 1px solid #ddd; background: #f8f8f8;'><strong>Updated By</strong></td>"
                + "        <td style='padding: 8px; border: 1px solid #ddd;'>" + approverName + "</td>"
                + "    </tr>"
                + "    <tr>"
                + "        <td style='padding: 8px; border: 1px solid #ddd; background: #f8f8f8;'><strong>Comments</strong></td>"
                + "        <td style='padding: 8px; border: 1px solid #ddd;'>" + comments + "</td>"
                + "    </tr>"
                + "</table>"

                + "<p style='margin-top: 15px;'>If you have any questions, feel free to reach out to your course instructor.</p>"

                + "<p style='margin-top: 15px;'>Best regards,</p>"
                + "<p style='font-weight: bold; color: #007bff;'>Trent International Group</p>"
                + "<p style='margin-top: -10px;'>Sydney HQ Division</p>"
                + "<p><a href='https://www.trentaustralia.com' style='color: #007bff; text-decoration: none;'>www.trentaustralia.com</a></p>"
                +"<img src='cid:companyLogo' alt='companyLogo' style='width:150px; height:auto;' /><br>"
                + "</div>";



        // Set email subject, recipient, and body
        messageHelper.setFrom("dummy");
//        messageHelper.setFrom("ss.newtoncollege.edu.sg@gmail.com");
        messageHelper.setTo(recipientEmail);
        messageHelper.setSubject("Mark Update for " + moduleName);
        messageHelper.setText(emailContent, true); // Enable HTML formatting

        try {
            mailSender.send(mimeMessage);
        } catch (MailException e) {
            throw new RuntimeException("Failed to send email with PDF", e);
        }
    }

    public String deleteSubmission(Long id) {
        Optional<StudentSubmission> submission = repository.findById(id);
        if (submission.isPresent()) {
            repository.deleteById(id);
            return "Submission deleted successfully.";
        }
        return "Submission not found.";
    }

    public String deleteSubmissionsByAssessmentId(Long trentAssessmentId) {
        List<StudentSubmission> submissions = repository.findByTrentAssessmentId(trentAssessmentId);
        if (submissions.isEmpty()) {
            return "No submissions found for the given assessment ID.";
        }
        repository.deleteAll(submissions);
        return "Submissions deleted successfully.";
    }

    // StudentSubmissionService.java — add this method
    public long countByAssessmentId(Long trentAssessmentId) {
        return repository.countByTrentAssessmentId(trentAssessmentId);
    }


}
