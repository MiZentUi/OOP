package core;

import java.util.ArrayList;
import java.util.List;

public class BlackBox {
    private static final List<String> logs = new ArrayList<>();

    public static void log(String record) {
        logs.add(record);
    }

    public static void print() {
        logs.forEach(System.out::println);
    }
}
