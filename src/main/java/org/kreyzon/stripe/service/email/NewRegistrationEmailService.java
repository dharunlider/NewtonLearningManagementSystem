package org.kreyzon.stripe.service.email;

import org.kreyzon.stripe.entity.RegistrationAdvance;
import org.kreyzon.stripe.entity.Student;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring5.SpringTemplateEngine;

import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;
import java.nio.charset.StandardCharsets;


@Service
public class NewRegistrationEmailService  {

    @Autowired
    private JavaMailSender javaMailSender;

    @Autowired
    private SpringTemplateEngine templateEngine;

    @Async
    public void sendEnrollmentConfirmation(Student student, RegistrationAdvance enrollment) {
        Context context = new Context();
        context.setVariable("name", student.getName());
        context.setVariable("nric", student.getNric());
        context.setVariable("email", student.getEmail());
        context.setVariable("phone", student.getPhone());
        context.setVariable("course", enrollment.getCourse());
        context.setVariable("enrollmentDate", enrollment.getEnrolledDate());
        context.setVariable("commencementDate", enrollment.getCommencementDate());

        String body = templateEngine.process("email/student-enrollment.html", context);

        MimeMessage mimeMessage = javaMailSender.createMimeMessage();
        try {
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED, StandardCharsets.UTF_8.name());
            helper.setTo(student.getEmail());
            helper.setSubject("Enrollment Confirmation - " + enrollment.getCourse());
            helper.setText(body, true);
            helper.setFrom("your-email@example.com");

            javaMailSender.send(mimeMessage);
        } catch (MessagingException e) {
            throw new RuntimeException("Failed to send email", e);
        }
    }
}
