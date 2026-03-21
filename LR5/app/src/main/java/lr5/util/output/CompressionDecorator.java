package lr5.util.output;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import lr5.model.output.OutputData;
import lr5.model.output.OutputType;

public class CompressionDecorator extends OutputDecorator {

    public CompressionDecorator(Output output) {
        super(output);
    }

    @Override
    public OutputData getData() {
        var data = output.getData();

        var bytes = data.getBytes();
        var byteStream = new ByteArrayOutputStream();
        try (var zipStream = new ZipOutputStream(byteStream)) {
            var entry = new ZipEntry(data.getFilename());
            entry.setSize(bytes.length);
            zipStream.putNextEntry(entry);
            zipStream.write(bytes);
            zipStream.closeEntry();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        var filenameParts = data.getFilename().split("\\.");
        filenameParts[filenameParts.length - 1] = "zip";

        data.setType(OutputType.ZIP);
        data.setFilename(String.join(".", filenameParts));
        data.setBytes(byteStream.toByteArray());

        return data;
    }
}
