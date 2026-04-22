package org.kreyzon.stripe.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service

public class EmailServices {
    @Autowired
    private JavaMailSender mailSender;
    public void sendApplicationAcceptedEmail(String toEmail, String studentName) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(toEmail);
        message.setSubject("Application Accepted");
        message.setText("Dear " + studentName + ",\n\nYour application has been accepted. Welcome to the course!\n\nBest regards,\nYour School");

        mailSender.send(message);
    }
}
