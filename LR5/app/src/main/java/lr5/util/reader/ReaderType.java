package lr5.util.reader;

import java.util.Arrays;

public enum ReaderType {
    CSV,
    JSON,
    XML;

    public static ReaderType fromFilename(String filename) {
        var ext = Arrays.asList(filename.split("\\.+")).getLast();
        return ReaderType.valueOf(ext.toUpperCase());
    }
}
