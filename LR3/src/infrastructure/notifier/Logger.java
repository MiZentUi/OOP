package infrastructure.notifier;

import java.util.ArrayList;
import java.util.List;

public class Logger implements Notifier {
    public List<String> logs;

    public Logger() {
        this.logs = new ArrayList<>();
    }

    public List<String> getLogs() {
        return new ArrayList<>(logs);
    }

    @Override
    public void notify(String to, String subject, String body) {
        logs.add(String.format(">> To: %s\n   Subject: %s\n   Body: %s\n", to, subject, body));
    }
}
