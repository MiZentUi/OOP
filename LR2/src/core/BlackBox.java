package core;

import java.util.ArrayList;
import java.util.List;

public class BlackBox {
    public record Record<K, V>(K key, V value) {}

    private static final List<Record<?, ?>> logs = new ArrayList<>();

    public static void log(Record<?, ?> record) {
        logs.add(record);
    }

    public static void print() {
        logs.forEach(r -> System.out.printf("%30s | %s %n", r.key, r.value));
    }
}
