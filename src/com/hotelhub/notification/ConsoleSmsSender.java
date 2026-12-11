package com.hotelhub.notification;

public class ConsoleSmsSender implements SmsSender {
    @Override
    public void sendSms(String phoneNumber, String message) {
        System.out.println("[SMS] To: " + phoneNumber + " | " + message);
    }
}
