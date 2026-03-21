package lr5.model.output;

import java.util.Arrays;

public enum OutputType {
    CSV,
    JSON,
    ZIP;

    public static OutputType fromFilename(String filename) {
        var ext = Arrays.asList(filename.split("\\.+")).getLast();
        return OutputType.valueOf(ext.toUpperCase());
    }
}
