package ru.edu.pr12;

public class NotificationService {
    static final String FALLBACK = "EMAIL→SMS: ";
    private final ChannelFactory factory;

    public NotificationService(ChannelFactory factory) {
        this.factory = factory;
    }

    public NotificationResult notify(NotificationRequest request) {
        if (request == null || request.type() == null) {
            return new NotificationResult(false, "Не указан канал");
        }
        if (request.message() == null || request.message().isBlank()) {
            return new NotificationResult(false, "Пустое сообщение");
        }
        NotificationResult first = tryChannel(request);
        if (first.success() || request.type() != ChannelType.EMAIL) {
            return first;
        }
        NotificationRequest retry = new NotificationRequest(
                ChannelType.SMS, request.recipient(), request.message());
        NotificationResult second = tryChannel(retry);
        return new NotificationResult(second.success(), FALLBACK + second.details());
    }

    private NotificationResult tryChannel(NotificationRequest request) {
        NotificationChannel channel = factory.get(request.type());
        if (!channel.supports(request)) {
            return new NotificationResult(false, "invalid recipient");
        }
        return channel.send(request);
    }
}
