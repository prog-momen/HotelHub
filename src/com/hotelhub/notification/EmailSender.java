package com.hotelhub.notification;

import com.hotelhub.model.value.Email;

public interface EmailSender {
    void sendEmail(Email recipient, String subject, String body);
}
