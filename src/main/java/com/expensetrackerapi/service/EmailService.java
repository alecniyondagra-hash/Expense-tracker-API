// Author: David
// Registration: 22773/2023

package com.expensetrackerapi.service;

import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    // Send OTP for account verification or password reset
    public void sendOtp(String toEmail, String otp, String subject) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(toEmail);
        message.setSubject(subject);
        message.setText("Your OTP code is: " + otp + "\n\nThis code expires in 10 minutes.");
        mailSender.send(message);
    }

    // Send budget exceeded alert
    public void sendBudgetAlert(String toEmail, Double spent, Double limit) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(toEmail);
        message.setSubject("Budget Alert - Expense Tracker");
        message.setText("Warning: You have exceeded your budget!\n\n"
                + "Budget limit: " + limit + "\n"
                + "Total spent: " + spent + "\n\n"
                + "Please review your expenses.");
        mailSender.send(message);
    }
}
