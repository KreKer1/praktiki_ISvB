package ru.edu.pr12;

public class NotificationService {
    private final ChannelFactory factory;

    public NotificationService(ChannelFactory factory) {
        this.factory = factory;
    }

    public NotificationResult notify(NotificationRequest request) {
        if (request == null || request.type() == null) {
            return new NotificationResult(false, "Не указан канал");
        }
        if (request.recipient() == null || request.recipient().isBlank()) {
            return new NotificationResult(false, "invalid recipient");
        }
        if (request.message() == null || request.message().isBlank()) {
            return new NotificationResult(false, "Пустое сообщение");
        }
        NotificationResult first = tryChannel(request);
        if (first.success() || request.type() != ChannelType.INTERNAL) {
            return first;
        }
        NotificationRequest retry = new NotificationRequest(
                ChannelType.EMAIL, request.recipient(), request.message());
        NotificationResult second = tryChannel(retry);
        return NotificationResult.internalFallback(first, second);
    }

    private NotificationResult tryChannel(NotificationRequest request) {
        NotificationChannel channel = factory.get(request.type());
        if (!channel.supports(request)) {
            return new NotificationResult(false, "invalid recipient");
        }
        return channel.send(request);
    }
}
