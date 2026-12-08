package ru.edu.pr12;

public class EmailChannel implements NotificationChannel {
    @Override
    public boolean supports(NotificationRequest request) {
        String address = request.recipient();
        return address != null && address.contains("@");
    }

    @Override
    public NotificationResult send(NotificationRequest request) {
        return new NotificationResult(true, "EMAIL: " + request.recipient());
    }
}
