package org.kreyzon.stripe.service.email;

import org.kreyzon.stripe.entity.RegistrationAdvance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import javax.mail.internet.MimeMessage;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private TemplateEngine templateEngine;

    public void sendApprovalEmailWithPdf(String studentEmail, RegistrationAdvance registrationAdvance) {
        try {
            // Prepare the evaluation context
            Context context = new Context();
            context.setVariable("registrationAdvance", registrationAdvance);
            context.setVariable("batch", registrationAdvance.getBatch());

            // Process the Thymeleaf template
            String htmlContent = templateEngine.process("email/registration-approval-email.html", context);

            // Create the email
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);
            helper.setTo(studentEmail);
            helper.setSubject("Your Course Registration Has Been Approved");
            helper.setText(htmlContent, true);

            // Send the email
            mailSender.send(message);
        } catch (Exception e) {
            // Handle exception
            e.printStackTrace();
        }
    }
}