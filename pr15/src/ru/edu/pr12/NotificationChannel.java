package ru.edu.pr12;

public interface NotificationChannel {
    boolean supports(NotificationRequest request);
    NotificationResult send(NotificationRequest request);
}
