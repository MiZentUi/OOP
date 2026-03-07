package infrastructure.notifier;

public interface Notifier {
    void notify(String to, String subject, String body);
}
