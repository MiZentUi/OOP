package lr5.util.service;

import lombok.AllArgsConstructor;
import lr5.model.Report;
import lr5.model.output.OutputType;
import lr5.util.converter.Converter;
import lr5.util.converter.CsvConverter;
import lr5.util.converter.JsonConverter;
import lr5.util.output.CompressionDecorator;
import lr5.util.output.EncryptionDecorator;
import lr5.util.output.FileData;
import lr5.util.output.Output;
import lr5.util.writer.Writer;

@AllArgsConstructor
public class WriterService {
    private ClientService clientService;
    private Writer writer;

    public void write(Report report, String filename) {
        var type = OutputType.fromFilename(filename);
        var converter = getConverter(type);
        Output output = new FileData(converter.convert(report, filename));

        if (clientService.getBoolean("Encryption?")) {
            output = new EncryptionDecorator(output);
        }

        if (clientService.getBoolean("Compression?")) {
            output = new CompressionDecorator(output);
        }

        writer.write(output.getData());
    }

    private Converter getConverter(OutputType type) {
        return switch (type) {
            case JSON -> new JsonConverter();
            case CSV -> new CsvConverter();
            default -> throw new IllegalArgumentException("Unexpected value: " + type);
        };
    }
}
