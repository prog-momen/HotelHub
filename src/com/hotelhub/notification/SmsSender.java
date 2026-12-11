package com.hotelhub.notification;

public interface SmsSender {
    void sendSms(String phoneNumber, String message);
}
