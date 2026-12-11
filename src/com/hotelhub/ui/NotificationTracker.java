package com.hotelhub.ui;

import com.hotelhub.model.value.Email;
import com.hotelhub.notification.EmailSender;
import com.hotelhub.notification.SmsSender;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class NotificationTracker implements EmailSender, SmsSender {
    private final EmailSender delegateEmailSender;
    private final SmsSender delegateSmsSender;
    private final List<String> sentEmails = new ArrayList<>();
    private final List<String> sentSmsMessages = new ArrayList<>();

    public NotificationTracker(EmailSender delegateEmailSender, SmsSender delegateSmsSender) {
        this.delegateEmailSender = Objects.requireNonNull(delegateEmailSender, "Delegate email sender is required.");
        this.delegateSmsSender = Objects.requireNonNull(delegateSmsSender, "Delegate SMS sender is required.");
    }

    @Override
    public void sendEmail(Email recipient, String subject, String body) {
        sentEmails.add(recipient + " | " + subject);
        delegateEmailSender.sendEmail(recipient, subject, body);
    }

    @Override
    public void sendSms(String phoneNumber, String message) {
        sentSmsMessages.add(phoneNumber + " | " + message);
        delegateSmsSender.sendSms(phoneNumber, message);
    }

    public List<String> getSentEmails() {
        return Collections.unmodifiableList(sentEmails);
    }

    public List<String> getSentSmsMessages() {
        return Collections.unmodifiableList(sentSmsMessages);
    }

    public void resetCounts() {
        sentEmails.clear();
        sentSmsMessages.clear();
    }
}
