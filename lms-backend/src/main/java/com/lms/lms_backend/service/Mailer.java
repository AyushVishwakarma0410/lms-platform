package com.lms.lms_backend.service;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class Mailer {
    private final ObjectProvider<JavaMailSender> sender;
    // Local testing only: messages contain approval links
    @org.springframework.beans.factory.annotation.Value("${app.mail.log-messages:false}")
    private boolean logMessages;

    public Mailer(ObjectProvider<JavaMailSender> sender) {
        this.sender = sender;
    }

    public void send(String to, String subject, String text) {
        if (logMessages) System.out.println("\n=== MAIL to " + to + " ===\n" + subject + "\n" + text + "\n");
        try {
            SimpleMailMessage m = new SimpleMailMessage();
            m.setTo(to);
            m.setSubject(subject);
            m.setText(text);
            sender.getObject().send(m);
        } catch (Exception e) {
            // Local development only: shows the message when mail is not set up
            System.out.println("MAIL NOT SENT: " + e.getMessage());
        }
    }
}
