package ru.edu.pr12;

// При повторе храним оба результата, чтобы отличить отказ от переключения.
public record NotificationResult(boolean success, String details,
                                 NotificationResult primary, NotificationResult fallback) {
    public NotificationResult(boolean success, String details) {
        this(success, details, null, null);
    }

    public static NotificationResult internalFallback(NotificationResult first, NotificationResult second) {
        return new NotificationResult(second.success(), "INTERNAL→EMAIL: " + second.details(), first, second);
    }
}
