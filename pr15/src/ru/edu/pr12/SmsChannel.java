package ru.edu.pr12;

public class SmsChannel implements NotificationChannel {
    @Override
    public boolean supports(NotificationRequest request) {
        String address = request.recipient();
        if (address == null || !address.startsWith("+") || address.length() < 11) {
            return false;
        }
        for (int i = 1; i < address.length(); i++) {
            char digit = address.charAt(i);
            if (digit < '0' || digit > '9') {
                return false;
            }
        }
        return true;
    }

    @Override
    public NotificationResult send(NotificationRequest request) {
        return new NotificationResult(true, "SMS: " + request.recipient());
    }
}
