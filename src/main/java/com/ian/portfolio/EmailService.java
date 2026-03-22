package com.ian.portfolio;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendContactEmail(String fromName,
                                  String fromEmail,
                                  String subject,
                                  String message) {
        try {
            SimpleMailMessage email = new SimpleMailMessage();
            email.setTo("njeruian52@gmail.com");
            email.setSubject("Portfolio Contact: " + subject);
            email.setText(
                "You have a new message from your portfolio!\n\n" +
                "Name: " + fromName + "\n" +
                "Email: " + fromEmail + "\n" +
                "Subject: " + subject + "\n\n" +
                "Message:\n" + message + "\n\n" +
                "Reply to: " + fromEmail
            );
            email.setReplyTo(fromEmail);
            mailSender.send(email);
        } catch (Exception e) {
            System.out.println("=============================");
            System.out.println("EMAIL ERROR: " + e.getMessage());
            System.out.println("CAUSE: " + e.getCause());
            System.out.println("=============================");
            throw new RuntimeException(e);
        }
    }
}