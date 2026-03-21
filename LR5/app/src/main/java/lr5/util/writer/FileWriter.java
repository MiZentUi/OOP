package lr5.util.writer;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

import lr5.model.output.OutputData;

public class FileWriter implements Writer {

    @Override
    public void write(OutputData data) {
        try {
            Files.write(Path.of(data.getFilename()), data.getBytes(), StandardOpenOption.CREATE,
                    StandardOpenOption.WRITE, StandardOpenOption.TRUNCATE_EXISTING);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
