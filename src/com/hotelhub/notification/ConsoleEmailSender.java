package com.hotelhub.notification;

import com.hotelhub.model.value.Email;

public class ConsoleEmailSender implements EmailSender {
    @Override
    public void sendEmail(Email recipient, String subject, String body) {
        System.out.println("[EMAIL] To: " + recipient + " | Subject: " + subject + " | " + body);
    }
}
