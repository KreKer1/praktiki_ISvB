package ru.edu.pr12;

public class InternalChannel implements NotificationChannel {
    @Override
    public boolean supports(NotificationRequest request) {
        String address = request.recipient();
        return address != null && !address.isBlank();
    }

    @Override
    public NotificationResult send(NotificationRequest request) {
        return new NotificationResult(true, "INTERNAL: " + request.recipient());
    }
}
