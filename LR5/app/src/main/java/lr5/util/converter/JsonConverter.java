package lr5.util.converter;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

import com.fasterxml.jackson.databind.ObjectMapper;

import lr5.model.Report;
import lr5.model.output.OutputData;
import lr5.model.output.OutputType;

public class JsonConverter implements Converter {
    private final ObjectMapper mapper;

    public JsonConverter() {
        mapper = new ObjectMapper();
    }

    @Override
    public OutputData convert(Report report, String filename) {
        try {
            var byteStream = new ByteArrayOutputStream();
            mapper.writerWithDefaultPrettyPrinter().writeValue(byteStream, report);
            return new OutputData(OutputType.JSON, filename, byteStream.toByteArray());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
