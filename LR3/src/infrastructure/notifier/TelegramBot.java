package infrastructure.notifier;

public class TelegramBot implements Notifier {
    private final String token;

    public TelegramBot(String token) {
        this.token = token;
    }

    @Override
    public void notify(String to, String subject, String body) {
        System.out.printf(">> Connecting to bot with %s token...\n", token);
        System.out.printf(">> Sending notification to %s\n   Subject: %s\n   Body: %s\n", to, subject, body);
    }
}
